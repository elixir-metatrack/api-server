package no.metatrack.server.ena;

import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import jakarta.ws.rs.QueryParam;

public record EnaSampleFilter(
        @Parameter(description = "Free text or accession. Every word has to match; words of three or more characters match as a prefix")
        @QueryParam("q") String text,

        @Parameter(description = "NCBI taxonomy ID, without its descendants")
        @QueryParam("taxId") Integer taxId,

        @Parameter(description = "Country name as used by ENA, e.g. Norway")
        @QueryParam("country") String country,

        @Parameter(description = "Earliest collection year")
        @QueryParam("fromYear") Integer fromYear,

        @Parameter(description = "Latest collection year")
        @QueryParam("toYear") Integer toYear) {}
