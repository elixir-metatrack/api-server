package no.metatrack.server.ena;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Public ENA sample as shown in a search result. Fields that ENA has no value for are null.")
public record EnaSampleSummary(
        @Schema(examples = "SAMEA120648595") String accession,
        @Schema(examples = "ERS28170707") String secondaryAccession,
        String title,
        Integer taxId,
        String scientificName,
        String country,
        @Schema(description = "The search index pads incomplete dates (2021 becomes 2021-01-01), so only the year is reliable")
        Integer collectionYear,
        String host,
        String strain,
        String centerName) {}
