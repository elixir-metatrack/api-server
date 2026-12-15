package no.metatrack.server.ena;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import no.metatrack.server.ena.BioSample.Value;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@ApplicationScoped
public class EnaSampleService {
    private static final Logger LOG = Logger.getLogger(EnaSampleService.class);

    static final int PAGE_SIZE = 25;
    static final String FIELDS = "description,TAXON,scientific_name,country,collection_date,host,strain,center_name,SRA-SAMPLE";
    // EBI Search refuses to page further than this.
    private static final int MAX_START = 100_000;
    private static final int MAX_TEXT_LENGTH = 200;
    // EBI Search rejects prefixes with fewer characters.
    private static final int MIN_PREFIX_LENGTH = 3;

    private static final Pattern ACCESSION = Pattern.compile("SAM(?:EA|N|D)\\d{1,15}");
    private static final Set<String> SHOWN_SEPARATELY = Set.of("title", "organism", "scientific_name", "ENA-CHECKLIST",
            "INSDC center name", "broker name", "SRA accession", "External Id", "Submitter Id");

    private final EbiClient ebiClient;

    public EnaSampleService(@RestClient EbiClient ebiClient) {
        this.ebiClient = ebiClient;
    }

    public EnaSamplePage search(EnaSampleFilter filter, int page) {
        if (page < 0 || (long) page * PAGE_SIZE > MAX_START) {
            throw new BadRequestException("Page must be between 0 and " + MAX_START / PAGE_SIZE);
        }
        String query = toQuery(filter);
        EbiSearchResponse response = callEbi(
                () -> ebiClient.searchSamples(query, FIELDS, page * PAGE_SIZE, PAGE_SIZE, "json"));

        List<EnaSampleSummary> items = response.entries() == null
                ? List.of()
                : response.entries().stream().map(EnaSampleService::toSummary).toList();
        long totalPages = (response.hitCount() + PAGE_SIZE - 1) / PAGE_SIZE;
        return new EnaSamplePage(items, page, PAGE_SIZE, response.hitCount(), totalPages);
    }

    public EnaSampleDetail getSample(String accession) {
        String normalized = accession.strip().toUpperCase(Locale.ROOT);
        if (!ACCESSION.matcher(normalized).matches()) {
            throw new BadRequestException("Sample accession must look like SAMEA120648595");
        }
        return toDetail(callEbi(() -> ebiClient.getSample(normalized)));
    }

    /**
     * Builds the Lucene query for EBI Search. User input only ever ends up as plain words, a quoted phrase or a
     * number, so it cannot add query syntax.
     */
    static String toQuery(EnaSampleFilter filter) {
        List<String> clauses = new ArrayList<>();
        if (filter.text() != null) {
            if (filter.text().length() > MAX_TEXT_LENGTH) {
                throw new BadRequestException("The search text is too long");
            }
            // Lower case also turns AND, OR and NOT into ordinary words.
            for (String word : filter.text().toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}_]+")) {
                if (!word.isEmpty()) {
                    clauses.add(word.length() < MIN_PREFIX_LENGTH ? word : word + "*");
                }
            }
        }
        if (filter.taxId() != null) {
            if (filter.taxId() <= 0) throw new BadRequestException("The taxonomy ID must be positive");
            clauses.add("TAXON:" + filter.taxId());
        }
        if (filter.country() != null) {
            String country = filter.country().replaceAll("[^\\p{L}\\p{N} '().,-]", " ").strip();
            if (country.length() > MAX_TEXT_LENGTH) throw new BadRequestException("The country is too long");
            if (!country.isEmpty()) clauses.add("country:\"" + country + "\"");
        }
        if (filter.fromYear() != null || filter.toYear() != null) {
            int from = filter.fromYear() == null ? 1000 : filter.fromYear();
            int to = filter.toYear() == null ? 9999 : filter.toYear();
            if (from < 1000 || to > 9999 || from > to) {
                throw new BadRequestException("The collection years are not a valid range");
            }
            clauses.add("collection_date:[" + from + "0101 TO " + to + "1231]");
        }
        if (clauses.isEmpty()) {
            throw new BadRequestException("Enter a search text or at least one filter");
        }
        return String.join(" AND ", clauses);
    }

    private static <T> T callEbi(Supplier<T> call) {
        T result;
        try {
            result = call.get();
        } catch (RuntimeException exception) {
            if (exception instanceof WebApplicationException failure
                    && failure.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                throw new NotFoundException("Sample not found in ENA");
            }
            LOG.warnf(exception, "ENA request failed");
            throw new WebApplicationException("ENA is unavailable", Response.Status.BAD_GATEWAY);
        }
        if (result == null) {
            throw new WebApplicationException("ENA returned an empty response", Response.Status.BAD_GATEWAY);
        }
        return result;
    }

    private static EnaSampleSummary toSummary(EbiSearchResponse.Entry entry) {
        String taxId = first(entry, "TAXON");
        String collectionDate = first(entry, "collection_date");
        return new EnaSampleSummary(
                entry.id(),
                first(entry, "SRA-SAMPLE"),
                first(entry, "description"),
                taxId != null && taxId.matches("\\d{1,9}") ? Integer.valueOf(taxId) : null,
                first(entry, "scientific_name"),
                first(entry, "country"),
                collectionDate != null && collectionDate.matches("\\d{4}.*")
                        ? Integer.valueOf(collectionDate.substring(0, 4))
                        : null,
                first(entry, "host"),
                first(entry, "strain"),
                first(entry, "center_name"));
    }

    private static String first(EbiSearchResponse.Entry entry, String field) {
        List<String> values = entry.fields() == null ? null : entry.fields().get(field);
        return values == null || values.isEmpty() ? null : values.getFirst();
    }

    private static EnaSampleDetail toDetail(BioSample sample) {
        Map<String, List<Value>> characteristics =
                sample.characteristics() == null ? Map.of() : sample.characteristics();
        Map<String, String> attributes = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        characteristics.forEach((name, values) -> {
            if (!SHOWN_SEPARATELY.contains(name)) attributes.put(name, text(values));
        });
        String title = text(characteristics.get("title"));
        return new EnaSampleDetail(
                sample.accession(),
                sample.sraAccession(),
                title != null ? title : sample.name(),
                sample.taxId(),
                text(characteristics.get("organism")),
                text(characteristics.get("ENA-CHECKLIST")),
                text(characteristics.get("INSDC center name")),
                text(characteristics.get("broker name")),
                attributes);
    }

    private static String text(List<Value> values) {
        if (values == null || values.isEmpty()) return null;
        return values.stream()
                .map(value -> value.unit() == null ? value.text() : value.text() + " " + value.unit())
                .collect(Collectors.joining("; "));
    }
}
