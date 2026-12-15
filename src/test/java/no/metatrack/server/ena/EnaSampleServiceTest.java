package no.metatrack.server.ena;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnaSampleServiceTest {
    private final EbiClient ebi = mock(EbiClient.class);
    private final EnaSampleService service = new EnaSampleService(ebi);

    @Test
    void combinesAllFilters() {
        assertEquals("pseudomonas* AND st AND TAXON:287 AND country:\"Norway\" AND collection_date:[20200101 TO 20211231]",
                EnaSampleService.toQuery(new EnaSampleFilter("Pseudomonas st", 287, " Norway ", 2020, 2021)));
        assertEquals("norpa_0003*", EnaSampleService.toQuery(text("NorPa_0003")));
        assertEquals("collection_date:[20200101 TO 99991231]",
                EnaSampleService.toQuery(new EnaSampleFilter(null, null, "", 2020, null)));
    }

    @Test
    void userInputCannotAddQuerySyntax() {
        assertEquals("a AND or AND not* AND country* AND sweden*",
                EnaSampleService.toQuery(text("a OR NOT (country:\"Sweden*")));
        assertEquals("country:\"Norway  OR country  Sweden\"",
                EnaSampleService.toQuery(new EnaSampleFilter(null, null, "Norway\" OR country:\"Sweden", null, null)));
    }

    @Test
    void invalidInputDoesNotCallEbi() {
        for (EnaSampleFilter filter : List.of(
                text(null), text("  -- "), text("x".repeat(201)),
                new EnaSampleFilter(null, 0, null, null, null),
                new EnaSampleFilter(null, null, null, 2022, 2021))) {
            assertThrows(BadRequestException.class, () -> service.search(filter, 0));
        }
        assertThrows(BadRequestException.class, () -> service.search(text("blood"), -1));
        assertThrows(BadRequestException.class, () -> service.search(text("blood"), 4001));
        assertThrows(BadRequestException.class, () -> service.getSample("../../search"));
        verifyNoInteractions(ebi);
    }

    @Test
    void mapsSearchResultAndPaging() {
        when(ebi.searchSamples("norpa*", EnaSampleService.FIELDS, 25, 25, "json")).thenReturn(new EbiSearchResponse(51,
                List.of(new EbiSearchResponse.Entry("SAMEA120648595", Map.of(
                        "description", List.of("NorPa_0003"), "TAXON", List.of("287"), "host", List.of(),
                        "collection_date", List.of("20210101"), "SRA-SAMPLE", List.of("ERS28170707"))))));

        EnaSamplePage page = service.search(text("norpa"), 1);

        assertEquals(51, page.totalElements());
        assertEquals(3, page.totalPages());
        assertEquals(new EnaSampleSummary("SAMEA120648595", "ERS28170707", "NorPa_0003", 287, null, null, 2021,
                null, null, null), page.items().getFirst());
    }

    @Test
    void detailSeparatesRecordFieldsFromAttributes() {
        when(ebi.getSample("SAMEA1")).thenReturn(new BioSample("SAMEA1", "ERS1", "fallback", 287, Map.of(
                "organism", List.of(new BioSample.Value("Pseudomonas aeruginosa", null)),
                "ENA-CHECKLIST", List.of(new BioSample.Value("ERC000011", null)),
                "host age", List.of(new BioSample.Value("45", "years")))));

        EnaSampleDetail sample = service.getSample(" samea1 ");

        assertEquals("fallback", sample.title());
        assertEquals("ERC000011", sample.checklist());
        assertNull(sample.brokerName());
        assertEquals(Map.of("host age", "45 years"), sample.attributes());
    }

    @Test
    void separatesUnknownSampleFromOutage() {
        when(ebi.getSample("SAMEA1")).thenThrow(new WebApplicationException(404));
        assertThrows(NotFoundException.class, () -> service.getSample("SAMEA1"));

        when(ebi.searchSamples(any(), any(), anyInt(), anyInt(), any())).thenThrow(new ProcessingException("timeout"));
        WebApplicationException outage =
                assertThrows(WebApplicationException.class, () -> service.search(text("blood"), 0));
        assertEquals(502, outage.getResponse().getStatus());
    }

    private static EnaSampleFilter text(String text) {
        return new EnaSampleFilter(text, null, null, null, null);
    }
}
