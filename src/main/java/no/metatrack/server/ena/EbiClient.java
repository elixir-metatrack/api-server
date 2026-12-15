package no.metatrack.server.ena;

import io.quarkus.cache.CacheResult;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Public EMBL-EBI services that serve ENA samples. EBI Search is used instead of the ENA Portal API because
 * it has a real free text index and answers much faster.
 */
@RegisterRestClient(configKey = "ebi-api")
@Produces(MediaType.APPLICATION_JSON)
public interface EbiClient {

    @GET
    @Path("/ebisearch/ws/rest/sra-sample")
    @CacheResult(cacheName = "ena-sample-search")
    EbiSearchResponse searchSamples(
            @QueryParam("query") String query,
            @QueryParam("fields") String fields,
            @QueryParam("start") int start,
            @QueryParam("size") int size,
            @QueryParam("format") String format);

    @GET
    @Path("/biosamples/samples/{accession}")
    @CacheResult(cacheName = "ena-sample")
    BioSample getSample(@PathParam("accession") String accession);
}
