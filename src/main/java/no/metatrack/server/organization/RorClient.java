package no.metatrack.server.organization;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/v2/organizations")
@RegisterRestClient(configKey = "ror-api")
@Produces(MediaType.APPLICATION_JSON)
public interface RorClient {

    @GET
    RorSearchResponse search(
            @QueryParam("query.advanced") String advancedQuery,
            @QueryParam("filter") String filter);
}
