package no.metatrack.server.ena;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

/** The parts of an EBI Search response that the sample search needs. Every field is a list, empty if not set. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EbiSearchResponse(long hitCount, List<Entry> entries) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Entry(String id, Map<String, List<String>> fields) {}
}
