package no.metatrack.server.ena;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/ena/samples")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "ENA", description = "European Nucleotide Archive")
public class EnaSampleController {

    @Inject
    EnaSampleService enaSampleService;

    @GET
    @Authenticated
    @Operation(summary = "Search public ENA samples", description = "Read-only search through EBI Search. "
            + "Needs a search text or at least one filter; all of them have to match. Nothing is stored in MetaTrack.")
    @APIResponse(responseCode = "200", description = "One page of matching samples")
    @APIResponse(responseCode = "400", description = "No filter given or invalid filter")
    @APIResponse(responseCode = "502", description = "ENA is unavailable")
    public EnaSamplePage search(@BeanParam EnaSampleFilter filter, @QueryParam("page") @DefaultValue("0") int page) {
        return enaSampleService.search(filter, page);
    }

    @GET
    @Path("/{accession}")
    @Authenticated
    @Operation(summary = "Get a public ENA sample", description = "Returns all submitted attributes of one sample by its BioSamples accession.")
    @APIResponse(responseCode = "200", description = "The sample")
    @APIResponse(responseCode = "404", description = "Sample not found in ENA")
    @APIResponse(responseCode = "502", description = "ENA is unavailable")
    public EnaSampleDetail getSample(@PathParam("accession") String accession) {
        return enaSampleService.getSample(accession);
    }
}
