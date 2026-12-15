package no.metatrack.server.ena.readiness;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record EnaChecklist(String id, String name, List<Field> fields) {

    public enum Requirement {
        @JsonAlias("mandatory") MANDATORY(3),
        @JsonAlias("recommended") RECOMMENDED(2),
        @JsonAlias("optional") OPTIONAL(1);

        final int weight;

        Requirement(int weight) {
            this.weight = weight;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Field(
            String name,
            @JsonProperty("cardinality") Requirement requirement,
            String description,
            String units,
            String regex,
            @JsonProperty("cv") List<String> allowedValues) {}
}
