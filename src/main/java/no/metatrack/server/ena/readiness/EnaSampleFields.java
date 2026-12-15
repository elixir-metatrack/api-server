package no.metatrack.server.ena.readiness;

import no.metatrack.server.sample.SampleResponse;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Maps MetaTrack sample fields to the field names of the ENA checklists. */
final class EnaSampleFields {
    static final String HOST_SCIENTIFIC_NAME = "host scientific name";

    record Mapping(String property, Function<SampleResponse, Object> getter) {}

    private static final Map<String, Mapping> MAPPINGS = new HashMap<>();

    static {
        map("collection date", "collectionDate", SampleResponse::collectionDate);
        map("geographic location (country and/or sea)", "location", SampleResponse::location);
        map("geographic location (region and locality)", "county", EnaSampleFields::region);
        map("geographic location (latitude)", "latitude", sample -> decimal(sample.latitude()));
        map("geographic location (longitude)", "longitude", sample -> decimal(sample.longitude()));
        map("lat_lon", "latitude", EnaSampleFields::latLon);
        map("isolation_source", "isolationSource", SampleResponse::isolationSource);
        map("isolation source host-associated", "isolationSourceHostAssociated",
                SampleResponse::isolationSourceHostAssociated);
        map("isolation source non-host-associated", "isolationSourceNonHostAssociated",
                SampleResponse::isolationSourceNonHostAssociated);
        map("isolate", "isolate", SampleResponse::isolate);
        map("strain", "strain", SampleResponse::strain);
        map("serovar", "serovar", SampleResponse::serovar);
        map("collected_by", "collectedBy", SampleResponse::collectedBy);
        map("collector name", "collectorName", SampleResponse::collectorName);
        map("collecting institution", "collectingInstitution", SampleResponse::collectingInstitution);
        map("environmental_sample", "environmentalSample", SampleResponse::environmentalSample);
        map("Is the sequenced pathogen host associated?", "hostAssociated", SampleResponse::hostAssociated);
        // The value is the taxon name of the host, which the readiness service looks up.
        map(HOST_SCIENTIFIC_NAME, "hostTaxId", SampleResponse::hostTaxId);
        map("host taxid", "hostTaxId", SampleResponse::hostTaxId);
        map("host health state", "hostHealthState", SampleResponse::hostHealthState);
        map("host common name", "hostCommonName", SampleResponse::hostCommonName);
        map("host subject id", "hostSubjectId", SampleResponse::hostSubjectId);
        map("host sex", "hostSex", SampleResponse::hostSex);
        map("host age", "hostAge", SampleResponse::hostAge);
        map("host habitat", "hostHabitat", SampleResponse::hostHabitat);
        map("host behaviour", "hostBehaviour", SampleResponse::hostBehaviour);
        map("influenza test method", "influenzaTestMethod", SampleResponse::influenzaTestMethod);
        map("influenza test result", "influenzaTestResult", SampleResponse::influenzaTestResult);
        map("influenza virus type", "influenzaVirusType", SampleResponse::influenzaVirusType);
        map("other pathogens tested", "otherPathogensTested", SampleResponse::otherPathogensTested);
        map("other pathogens test result", "otherPathogensTestResult", SampleResponse::otherPathogensTestResult);
    }

    private EnaSampleFields() {}

    /** The built-in sample property behind a checklist field, or null if it needs a custom field. */
    static String property(String checklistField) {
        Mapping mapping = MAPPINGS.get(checklistField);
        return mapping == null ? null : mapping.property();
    }

    /** Built-in fields win; custom fields match by name, ignoring case and punctuation. */
    static String value(SampleResponse sample, String checklistField) {
        Mapping mapping = MAPPINGS.get(checklistField);
        Object value = mapping == null ? null : mapping.getter().apply(sample);
        if (value == null && mapping == null && sample.customMetadata() != null) {
            String wanted = customFieldKey(checklistField);
            value = sample.customMetadata().entrySet().stream()
                    .filter(entry -> customFieldKey(entry.getKey()).equals(wanted))
                    .map(Map.Entry::getValue)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(null);
        }
        return value == null || value.toString().isBlank() ? null : value.toString().strip();
    }

    static String customFieldKey(String checklistField) {
        String key = checklistField.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "_").replaceAll("^_|_$", "");
        return key.length() > 64 ? key.substring(0, 64) : key;
    }

    private static void map(String checklistField, String property, Function<SampleResponse, Object> getter) {
        MAPPINGS.put(checklistField, new Mapping(property, getter));
    }

    private static String region(SampleResponse sample) {
        return Stream.of(sample.county(), sample.commune())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(", "));
    }

    private static String latLon(SampleResponse sample) {
        if (sample.latitude() == null || sample.longitude() == null) return null;
        return decimal(Math.abs(sample.latitude())) + (sample.latitude() < 0 ? " S " : " N ")
                + decimal(Math.abs(sample.longitude())) + (sample.longitude() < 0 ? " W" : " E");
    }

    private static String decimal(Double value) {
        return value == null ? null : BigDecimal.valueOf(value).toPlainString();
    }
}
