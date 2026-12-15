package no.metatrack.server.ena.readiness;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import no.metatrack.server.ena.readiness.EnaChecklist.Requirement;
import no.metatrack.server.ena.readiness.EnaReadinessReport.Action;
import no.metatrack.server.ena.readiness.EnaReadinessReport.Problem;
import no.metatrack.server.sample.Sample;
import no.metatrack.server.sample.SampleResponse;
import no.metatrack.server.taxon.TaxonResponse;
import no.metatrack.server.taxon.TaxonomyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnaReadinessServiceTest {
    private final EnaChecklistCatalog catalog = new EnaChecklistCatalog(new ObjectMapper());
    private final TaxonomyService taxonomy = mock(TaxonomyService.class);
    private final EnaReadinessService service = new EnaReadinessService(taxonomy);

    @BeforeEach
    void knowsTaxa() {
        when(taxonomy.getTaxon(anyString())).thenReturn(new TaxonResponse("Some taxon", "1"));
    }

    @Test
    void readsAllBundledChecklists() {
        assertEquals(5, catalog.all().size());
        assertEquals(6, count("ERC000028", Requirement.MANDATORY));
        assertEquals(3, count("ERC000028", Requirement.RECOMMENDED));
        assertEquals(11, count("ERC000028", Requirement.OPTIONAL));
        assertThrows(BadRequestException.class, () -> catalog.get("ERC999999"));
    }

    @Test
    void missingIsolateBlocksThePathogenChecklistButNotTheDefault() {
        SampleResponse sample = sample(s -> {});

        assertEquals(1, check("ERC000011", sample).readySampleCount());

        EnaReadinessReport report = check("ERC000028", sample);
        assertEquals(0, report.readySampleCount());
        assertEquals(List.of("isolate"), report.samples().getFirst().blockingFields());
        Action first = report.actions().getFirst();
        assertEquals("isolate", first.field());
        assertEquals(Problem.MISSING, first.problem());
        assertTrue(first.blocking());
    }

    @Test
    void placeholderPassesButLowersTheScore() {
        // ERC000028: 6 mandatory, 3 recommended, 11 optional fields, so 3*6 + 2*3 + 11 = 35 points.
        EnaReadinessReport real = check("ERC000028", sample(s -> {
            s.isolate = "i1";
            s.hostHealthState = "diseased";
        }));
        EnaReadinessReport placeholder = check("ERC000028", sample(s -> s.isolate = "i1"));

        assertEquals(51, real.score());
        assertEquals(43, placeholder.score());
        assertEquals(1, placeholder.readySampleCount());
        Action action = action(placeholder, "host health state");
        assertEquals(Problem.PLACEHOLDER, action.problem());
        assertFalse(action.blocking());
    }

    @Test
    void invalidChoiceBlocksAndSuggestsTheAllowedValue() {
        EnaReadinessReport report = check("ERC000011", sample(s -> s.location = "norway: Oslo"));

        assertEquals(0, report.readySampleCount());
        assertEquals("\"norway: Oslo\" is not an allowed value. Use \"Norway\".",
                action(report, "geographic location (country and/or sea)").hint());
    }

    @Test
    void measurementsNeedAUnit() {
        EnaChecklist.Field hostAge = catalog.get("ERC000033").fields().stream()
                .filter(field -> field.name().equals("host age")).findFirst().orElseThrow();

        assertNull(EnaReadinessService.validationError(hostAge, "45 years"));
        assertTrue(EnaReadinessService.validationError(hostAge, "45").contains("no unit"));
        assertTrue(EnaReadinessService.validationError(hostAge, "old years").contains("format"));
    }

    @Test
    void coordinatesMatchTheChecklistFormat() {
        EnaReadinessReport report = check("ERC000029", sample(s -> {
            s.latitude = 69.6492;
            s.longitude = -0.00001;
        }));
        assertTrue(report.actions().stream().noneMatch(action -> action.field().startsWith("geographic location (l")));
    }

    @Test
    void customFieldsFillChecklistFieldsMetatrackDoesNotHave() {
        SampleResponse without = sample(s -> {});
        SampleResponse with = SampleResponse.fromEntity(entity(s -> {}), Map.of("virus_identifier", "V1"));

        assertTrue(action(check("ERC000033", without), "virus identifier").hint().contains("key virus_identifier"));
        assertTrue(check("ERC000033", with).actions().stream()
                .noneMatch(action -> action.field().equals("virus identifier")));
    }

    @Test
    void taxonProblems() {
        assertEquals(List.of("tax_id"),
                check("ERC000011", sample(s -> s.taxId = null)).samples().getFirst().blockingFields());

        when(taxonomy.getTaxon("287")).thenThrow(new WebApplicationException(404));
        assertEquals(Problem.INVALID, action(check("ERC000011", sample(s -> {})), "tax_id").problem());
    }

    @Test
    void taxonomyOutageIsAWarningAndNotAProblemOfTheSample() {
        TaxonomyService down = mock(TaxonomyService.class);
        when(down.getTaxon(anyString())).thenThrow(new ProcessingException("refused"));

        EnaReadinessReport report = new EnaReadinessService(down).check(catalog.get("ERC000011"),
                List.of(sample(s -> {}), sample(s -> {})));

        assertEquals(2, report.readySampleCount());
        assertEquals(1, report.warnings().size());
        verify(down, times(1)).getTaxon(anyString());
    }

    @Test
    void groupsTheSameProblemOverSamples() {
        EnaReadinessReport report = check("ERC000028", sample(s -> s.name = "a"), sample(s -> s.name = "b"),
                sample(s -> s.name = "c"), sample(s -> s.name = "d"));

        assertEquals(4, action(report, "isolate").sampleCount());
        assertEquals(List.of("a", "b", "c"), action(report, "isolate").exampleSamples());
        assertEquals(24, report.coverage().getFirst().total());
    }

    @Test
    void emptyProjectHasNothingToReport() {
        EnaReadinessReport report = check("ERC000011");
        assertEquals(0, report.sampleCount());
        assertEquals(0, report.score());
        assertEquals(List.of(), report.actions());
    }

    private EnaReadinessReport check(String checklist, SampleResponse... samples) {
        return service.check(catalog.get(checklist), List.of(samples));
    }

    private static Action action(EnaReadinessReport report, String field) {
        return report.actions().stream().filter(action -> action.field().equals(field)).findFirst().orElseThrow();
    }

    private long count(String checklist, Requirement requirement) {
        return catalog.get(checklist).fields().stream().filter(field -> field.requirement() == requirement).count();
    }

    /** Same content as a row of the UNN seed data. */
    private static SampleResponse sample(Consumer<Sample> changes) {
        return SampleResponse.fromEntity(entity(changes), Map.of());
    }

    private static Sample entity(Consumer<Sample> changes) {
        Sample sample = new Sample();
        sample.name = "NorPa_0001";
        sample.taxId = 287;
        sample.hostTaxId = 9606;
        sample.isolationSource = "Blood";
        sample.collectionDate = LocalDate.of(2021, 11, 16);
        sample.location = "Norway";
        sample.hostHealthState = "not applicable";
        changes.accept(sample);
        return sample;
    }
}
