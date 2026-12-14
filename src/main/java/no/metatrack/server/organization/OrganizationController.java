package no.metatrack.server.organization;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/organizations")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Organizations", description = "Organization lookup in the Research Organization Registry (ROR)")
public class OrganizationController {

    @Inject
    OrganizationSearchService organizationSearchService;

    @GET
    @Path("/search")
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Search organizations", description = "Type-ahead search over active ROR organizations. "
            + "Every word of the query is matched as a prefix of an organization name, alias or acronym; "
            + "at most 20 organizations are returned.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Matching organizations"),
            @APIResponse(responseCode = "400", description = "Missing, too short or too long search query"),
            @APIResponse(responseCode = "401", description = "Authentication required"),
            @APIResponse(responseCode = "502", description = "ROR is unavailable")
    })
    public List<OrganizationSuggestion> search(
            @Parameter(description = "Search term with at least 2 letters or digits", required = true)
            @QueryParam("q") String query) {
        if (query == null) {
            throw new BadRequestException("A search query is required");
        }
        return organizationSearchService.search(query);
    }
}
