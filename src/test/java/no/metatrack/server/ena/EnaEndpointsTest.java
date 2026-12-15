package no.metatrack.server.ena;

import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.quarkus.test.security.TestSecurity;
import no.metatrack.server.auth.keycloak.ProfileClientTestProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@QuarkusTest
@TestProfile(ProfileClientTestProfile.class)
class EnaEndpointsTest {
    @TestHTTPResource
    URI baseUri;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private EnaSampleService samples;

    @BeforeEach
    void installMocks() {
        samples = mock(EnaSampleService.class);
        QuarkusMock.installMockForType(samples, EnaSampleService.class);
    }

    @Test
    void anonymousCallerIsRejected() throws Exception {
        for (String path : List.of("/api/ena/samples?q=blood", "/api/ena/samples/SAMEA1")) {
            assertEquals(401, get(path).statusCode(), path);
        }
        verifyNoInteractions(samples);
    }

    @Test
    @TestSecurity(user = "searcher")
    void passesQueryParametersToTheSearch() throws Exception {
        EnaSampleFilter filter = new EnaSampleFilter("blood culture", 287, "Norway", 2020, 2021);
        when(samples.search(filter, 2)).thenReturn(new EnaSamplePage(List.of(), 2, 25, 0, 0));

        assertEquals(200, get("/api/ena/samples?q=blood%20culture&taxId=287&country=Norway"
                + "&fromYear=2020&toYear=2021&page=2").statusCode());
        verify(samples).search(filter, 2);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return httpClient.send(HttpRequest.newBuilder(baseUri.resolve(path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
