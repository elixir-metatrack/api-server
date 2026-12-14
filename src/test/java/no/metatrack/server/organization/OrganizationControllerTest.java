package no.metatrack.server.organization;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@QuarkusTest
@TestProfile(ProfileClientTestProfile.class)
class OrganizationControllerTest {
    @TestHTTPResource
    URI baseUri;

    @Inject
    ObjectMapper mapper;

    private OrganizationSearchService organizationSearchService;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void installServiceMock() {
        organizationSearchService = mock(OrganizationSearchService.class);
        QuarkusMock.installMockForType(organizationSearchService, OrganizationSearchService.class);
    }

    @Test
    void anonymousCallerIsRejected() throws Exception {
        assertEquals(401, get("/api/organizations/search?q=oslo").statusCode());
        verifyNoInteractions(organizationSearchService);
    }

    @Test
    @TestSecurity(user = "picker")
    void returnsSuggestionsAsJsonArray() throws Exception {
        when(organizationSearchService.search("univ trom")).thenReturn(List.of(new OrganizationSuggestion(
                "https://ror.org/00wge5k78", "UiT The Arctic University of Norway", List.of("UiT"), "Tromsø", "Norway")));

        HttpResponse<String> response = get("/api/organizations/search?q=univ%20trom");

        assertEquals(200, response.statusCode());
        assertEquals(mapper.readTree("[{\"rorId\":\"https://ror.org/00wge5k78\","
                        + "\"name\":\"UiT The Arctic University of Norway\",\"acronyms\":[\"UiT\"],"
                        + "\"city\":\"Tromsø\",\"country\":\"Norway\"}]"),
                mapper.readTree(response.body()));
    }

    @Test
    @TestSecurity(user = "picker")
    void missingQueryIsABadRequest() throws Exception {
        assertEquals(400, get("/api/organizations/search").statusCode());
        verifyNoInteractions(organizationSearchService);
    }

    @Test
    @TestSecurity(user = "picker")
    void unavailableRegistryIsABadGateway() throws Exception {
        when(organizationSearchService.search("oslo")).thenThrow(
                new WebApplicationException("Organization registry is unavailable", Response.Status.BAD_GATEWAY));

        assertEquals(502, get("/api/organizations/search?q=oslo").statusCode());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return httpClient.send(HttpRequest.newBuilder(baseUri.resolve(path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
