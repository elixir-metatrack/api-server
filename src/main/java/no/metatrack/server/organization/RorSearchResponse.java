package no.metatrack.server.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** The parts of a ROR v2 search response that the organization picker needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RorSearchResponse(List<Organization> items) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Organization(String id, List<Name> names, List<Location> locations) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Name(String value, List<String> types) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(@JsonProperty("geonames_details") GeonamesDetails geonamesDetails) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeonamesDetails(String name, @JsonProperty("country_name") String countryName) {}
}
