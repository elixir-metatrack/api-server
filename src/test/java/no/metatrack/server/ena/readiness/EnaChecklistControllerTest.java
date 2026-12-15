package no.metatrack.server.ena.readiness;

import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.quarkus.test.security.TestSecurity;
import no.metatrack.server.auth.keycloak.ProfileClientTestProfile;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestProfile(ProfileClientTestProfile.class)
class EnaChecklistControllerTest {
    @TestHTTPResource
    URI baseUri;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void anonymousCallerIsRejected() throws Exception {
        for (String path : List.of("/api/ena/checklists", "/api/projects/1/ena-readiness")) {
            assertEquals(401, get(path).statusCode(), path);
        }
    }

    @Test
    @TestSecurity(user = "viewer")
    void listsChecklists() throws Exception {
        assertTrue(get("/api/ena/checklists").body().contains("{\"id\":\"ERC000011\",\"name\":\"ENA default\"}"));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return httpClient.send(HttpRequest.newBuilder(baseUri.resolve(path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
