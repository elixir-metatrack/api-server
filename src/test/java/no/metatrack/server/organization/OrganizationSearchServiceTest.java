package no.metatrack.server.organization;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import no.metatrack.server.organization.RorSearchResponse.GeonamesDetails;
import no.metatrack.server.organization.RorSearchResponse.Location;
import no.metatrack.server.organization.RorSearchResponse.Name;
import no.metatrack.server.organization.RorSearchResponse.Organization;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OrganizationSearchServiceTest {
    private final RorClient ror = mock(RorClient.class);
    private final OrganizationSearchService service = new OrganizationSearchService(ror);

    @Test
    void everyWordBecomesAPrefixThatMustMatch() {
        assertEquals("names.value:oslo*", OrganizationSearchService.toRorQuery("  Oslo "));
        assertEquals("names.value:univ* AND names.value:trom*", OrganizationSearchService.toRorQuery("Univ trom"));
        assertEquals("names.value:tromsø*", OrganizationSearchService.toRorQuery("Tromsø"));
    }

    @Test
    void punctuationNeverReachesTheRorQuerySyntax() {
        assertEquals("names.value:st* AND names.value:olav* AND names.value:s*",
                OrganizationSearchService.toRorQuery("St. Olav's"));
        assertEquals("names.value:a* AND names.value:b* AND names.value:c*",
                OrganizationSearchService.toRorQuery("a/b (c*"));
        assertEquals("names.value:status* AND names.value:withdrawn*",
                OrganizationSearchService.toRorQuery("status:withdrawn\""));
    }

    @Test
    void tooShortOrTooLongQueriesDoNotCallRor() {
        for (String query : List.of("", "  ", "a", ".-/", "x".repeat(101))) {
            assertThrows(BadRequestException.class, () -> service.search(query));
        }
        verifyNoInteractions(ror);
    }

    @Test
    void mapsDisplayNameAcronymsAndFirstLocation() {
        when(ror.search("names.value:uit*", "status:active")).thenReturn(new RorSearchResponse(List.of(
                new Organization("https://ror.org/00wge5k78",
                        List.of(new Name("Universitetet i Tromsø", List.of("label")),
                                new Name("UiT", List.of("acronym")),
                                new Name("UiT The Arctic University of Norway", List.of("ror_display", "label"))),
                        List.of(new Location(new GeonamesDetails("Tromsø", "Norway")))),
                new Organization("https://ror.org/036e7je91",
                        List.of(new Name("International Association of Public Transport", List.of("ror_display"))),
                        null),
                new Organization("https://ror.org/000000000", List.of(new Name("No display name", List.of("alias"))), null))));

        assertEquals(List.of(
                        new OrganizationSuggestion("https://ror.org/00wge5k78", "UiT The Arctic University of Norway",
                                List.of("UiT"), "Tromsø", "Norway"),
                        new OrganizationSuggestion("https://ror.org/036e7je91",
                                "International Association of Public Transport", List.of(), null, null)),
                service.search("UiT"));
        verify(ror).search("names.value:uit*", "status:active");
    }

    @Test
    void emptyRorAnswerGivesNoSuggestions() {
        when(ror.search(anyString(), anyString())).thenReturn(new RorSearchResponse(null));
        assertEquals(List.of(), service.search("oslo"));
    }

    @Test
    void rorFailureIsReportedAsBadGateway() {
        when(ror.search(anyString(), anyString())).thenThrow(new ProcessingException("timeout"));
        WebApplicationException failure = assertThrows(WebApplicationException.class, () -> service.search("oslo"));
        assertEquals(502, failure.getResponse().getStatus());
    }
}
