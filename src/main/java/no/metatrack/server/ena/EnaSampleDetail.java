package no.metatrack.server.ena;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Public ENA sample with every attribute the submitter provided.")
public record EnaSampleDetail(
        String accession,
        String secondaryAccession,
        String title,
        Integer taxId,
        String scientificName,
        @Schema(description = "ENA checklist the sample was submitted with", examples = "ERC000011") String checklist,
        String centerName,
        String brokerName,
        Map<String, String> attributes) {}
