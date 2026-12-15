package no.metatrack.server.ena;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

/** The parts of a BioSamples record that the sample detail view needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BioSample(
        String accession,
        String sraAccession,
        String name,
        Integer taxId,
        Map<String, List<Value>> characteristics) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Value(String text, String unit) {}
}
