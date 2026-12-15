package no.metatrack.server.ena.readiness;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import no.metatrack.server.ena.readiness.EnaChecklist.Field;
import no.metatrack.server.ena.readiness.EnaChecklist.Requirement;
import no.metatrack.server.ena.readiness.EnaReadinessReport.Action;
import no.metatrack.server.ena.readiness.EnaReadinessReport.Coverage;
import no.metatrack.server.ena.readiness.EnaReadinessReport.Problem;
import no.metatrack.server.ena.readiness.EnaReadinessReport.SampleResult;
import no.metatrack.server.sample.SampleResponse;
import no.metatrack.server.taxon.TaxonResponse;
import no.metatrack.server.taxon.TaxonomyService;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Checks sample metadata against an ENA checklist. Read-only: it never changes samples and never contacts ENA.
 *
 * <p>Two separate results per sample:
 * <ul>
 *     <li>ready: tax ID set, every mandatory field has a value and no value breaks the checklist rules.
 *     <li>score: weighted completeness as in BioDiv-FC deliverable D6.2 (mandatory 3, recommended 2, optional 1).
 *     Placeholders such as "not provided" are accepted by ENA but do not count as filled.
 * </ul>
 */
@ApplicationScoped
public class EnaReadinessService {
    private static final Logger LOG = Logger.getLogger(EnaReadinessService.class);

    private static final String TAX_ID = "tax_id";
    private static final int EXAMPLE_SAMPLES = 3;
    private static final Set<String> PLACEHOLDERS = Set.of("missing", "not applicable", "not collected", "not provided",
            "restricted access", "none", "unknown", "n/a", "na", "-");

    private final TaxonomyService taxonomyService;

    public EnaReadinessService(TaxonomyService taxonomyService) {
        this.taxonomyService = taxonomyService;
    }

    public EnaReadinessReport check(EnaChecklist checklist, List<SampleResponse> samples) {
        Taxa taxa = new Taxa();
        Map<String, ActionBuilder> actions = new LinkedHashMap<>();
        Map<Requirement, Integer> filledByRequirement = new EnumMap<>(Requirement.class);
        List<SampleResult> results = new ArrayList<>();
        int maximum = checklist.fields().stream().mapToInt(field -> field.requirement().weight).sum();

        for (SampleResponse sample : samples) {
            List<Finding> findings = new ArrayList<>();
            checkTaxId(sample, taxa).ifPresent(findings::add);

            int points = 0;
            for (Field field : checklist.fields()) {
                Optional<Finding> finding = checkField(field, sample, taxa);
                if (finding.isPresent()) {
                    findings.add(finding.get());
                } else {
                    points += field.requirement().weight;
                    filledByRequirement.merge(field.requirement(), 1, Integer::sum);
                }
            }

            for (Finding finding : findings) {
                // Missing optional fields lower the score, but listing them would bury the steps that matter.
                if (finding.requirement() == Requirement.OPTIONAL && finding.problem() != Problem.INVALID) continue;
                actions.computeIfAbsent(finding.field() + finding.problem(), key -> new ActionBuilder(finding))
                        .add(sample.name());
            }
            List<String> blocking = findings.stream().filter(Finding::blocking).map(Finding::field).toList();
            int score = maximum == 0 ? 0 : Math.round(100f * points / maximum);
            results.add(new SampleResult(sample.id(), sample.name(), score, blocking.isEmpty(), blocking));
        }

        return new EnaReadinessReport(
                checklist.id(),
                checklist.name(),
                samples.size(),
                (int) results.stream().filter(SampleResult::ready).count(),
                (int) Math.round(results.stream().mapToInt(SampleResult::score).average().orElse(0)),
                coverage(checklist, samples.size(), filledByRequirement),
                actions.values().stream()
                        .map(ActionBuilder::build)
                        .sorted(Comparator.comparing(Action::blocking).reversed()
                                .thenComparing(Action::requirement)
                                .thenComparing(Action::sampleCount, Comparator.reverseOrder()))
                        .toList(),
                results,
                taxa.unavailable
                        ? List.of("The taxonomy service is unavailable, so tax IDs were not verified.")
                        : List.of());
    }

    private static List<Coverage> coverage(EnaChecklist checklist, int sampleCount, Map<Requirement, Integer> filled) {
        return Arrays.stream(Requirement.values())
                .map(requirement -> new Coverage(
                        requirement,
                        filled.getOrDefault(requirement, 0),
                        sampleCount * (int) checklist.fields().stream()
                                .filter(field -> field.requirement() == requirement)
                                .count()))
                .filter(coverage -> coverage.total() > 0)
                .toList();
    }

    /** ENA requires a taxon on every sample, independent of the checklist. */
    private static Optional<Finding> checkTaxId(SampleResponse sample, Taxa taxa) {
        if (sample.taxId() == null) {
            return Optional.of(new Finding(TAX_ID, Requirement.MANDATORY, Problem.MISSING, true, "taxId",
                    "Set the NCBI taxonomy ID of the organism.", "Every ENA sample needs a taxon."));
        }
        if (!taxa.exists(sample.taxId())) {
            return Optional.of(new Finding(TAX_ID, Requirement.MANDATORY, Problem.INVALID, true, "taxId",
                    "Tax ID " + sample.taxId() + " was not found in the NCBI taxonomy.",
                    "Every ENA sample needs a taxon."));
        }
        return Optional.empty();
    }

    private static Optional<Finding> checkField(Field field, SampleResponse sample, Taxa taxa) {
        String value = EnaSampleFields.value(sample, field.name());
        if (value == null) {
            return Optional.of(finding(field, Problem.MISSING, missingHint(field)));
        }
        if (field.name().equals(EnaSampleFields.HOST_SCIENTIFIC_NAME)) {
            // Without the taxonomy service the name is unknown, but it can still be looked up on submission.
            return taxa.exists(sample.hostTaxId())
                    ? Optional.empty()
                    : Optional.of(finding(field, Problem.INVALID,
                            "Host tax ID " + value + " was not found in the NCBI taxonomy."));
        }
        String error = validationError(field, value);
        if (error != null) return Optional.of(finding(field, Problem.INVALID, error));
        if (isPlaceholder(value)) {
            return Optional.of(finding(field, Problem.PLACEHOLDER,
                    "\"" + value + "\" is a placeholder. ENA accepts terms like \"not provided\", but a real value "
                            + "makes the data more useful."));
        }
        return Optional.empty();
    }

    static boolean isPlaceholder(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return PLACEHOLDERS.contains(normalized) || normalized.startsWith("missing:");
    }

    /** Returns what is wrong with the value, or null if it fits the checklist. */
    static String validationError(Field field, String value) {
        List<String> allowed = field.allowedValues();
        if (allowed != null && !allowed.isEmpty()) {
            if (allowed.contains(value)) return null;
            // "norway" or "Norway: Oslo" instead of "Norway"
            String start = value.split(":", 2)[0].strip();
            return allowed.stream()
                    .filter(candidate -> candidate.equalsIgnoreCase(value) || candidate.equalsIgnoreCase(start))
                    .findFirst()
                    .map(match -> "\"" + value + "\" is not an allowed value. Use \"" + match + "\".")
                    .orElseGet(() -> "\"" + value + "\" is not an allowed value. " + (allowed.size() <= 20
                            ? "Use one of: " + String.join(", ", allowed) + "."
                            : "See the ENA checklist for the list of values."));
        }
        if (field.regex() == null || field.regex().isEmpty()) return null;

        String number = value;
        // Coordinates are always decimal degrees; every other measurement needs its unit next to the number.
        boolean needsUnit = field.units() != null && !field.units().isEmpty() && !field.units().equals("DD");
        if (needsUnit && !isPlaceholder(value)) {
            String[] parts = value.split("\\s+", 2);
            if (parts.length < 2) return "\"" + value + "\" has no unit. Write it like \"45 " + field.units() + "\".";
            number = parts[0];
        }
        return number.matches(field.regex()) ? null : "\"" + value + "\" does not have the format ENA expects.";
    }

    private static String missingHint(Field field) {
        if (field.name().equals("isolate")) {
            return "Fill in isolate. If there is no separate isolate ID, the sample name can be used.";
        }
        if (field.name().equals(EnaSampleFields.HOST_SCIENTIFIC_NAME)) {
            return "Set hostTaxId. The scientific name is looked up from it.";
        }
        if (field.name().equals("lat_lon")) return "Fill in latitude and longitude.";
        String property = EnaSampleFields.property(field.name());
        return property != null
                ? "Fill in " + property + "."
                : "MetaTrack has no such field. Add a custom field with the key "
                        + EnaSampleFields.customFieldKey(field.name()) + ".";
    }

    private static Finding finding(Field field, Problem problem, String hint) {
        boolean blocking = problem == Problem.INVALID
                || problem == Problem.MISSING && field.requirement() == Requirement.MANDATORY;
        return new Finding(field.name(), field.requirement(), problem, blocking,
                EnaSampleFields.property(field.name()), hint, field.description());
    }

    private record Finding(String field, Requirement requirement, Problem problem, boolean blocking, String property,
                           String hint, String description) {}

    private static final class ActionBuilder {
        private final Finding finding;
        private final List<String> examples = new ArrayList<>();
        private int sampleCount;

        ActionBuilder(Finding finding) {
            this.finding = finding;
        }

        void add(String sampleName) {
            sampleCount++;
            if (examples.size() < EXAMPLE_SAMPLES) examples.add(sampleName);
        }

        Action build() {
            return new Action(finding.field(), finding.requirement(), finding.problem(), finding.blocking(),
                    finding.property(), finding.hint(), finding.description(), sampleCount, List.copyOf(examples));
        }
    }

    /** Looks up every tax ID once per report and stops asking after the first failure. */
    private final class Taxa {
        private final Map<Integer, Boolean> known = new HashMap<>();
        private boolean unavailable;

        boolean exists(Integer taxId) {
            if (known.containsKey(taxId)) return known.get(taxId);
            if (unavailable) return true;
            boolean exists;
            try {
                TaxonResponse taxon = taxonomyService.getTaxon(taxId.toString());
                exists = taxon != null && taxon.name() != null;
            } catch (RuntimeException exception) {
                if (exception instanceof WebApplicationException failure && failure.getResponse().getStatus() == 404) {
                    exists = false;
                } else {
                    LOG.warnf(exception, "Taxonomy lookup failed during ENA readiness check");
                    unavailable = true;
                    return true;
                }
            }
            known.put(taxId, exists);
            return exists;
        }
    }
}
