package no.metatrack.server.ena.readiness;

import no.metatrack.server.ena.readiness.EnaChecklist.Requirement;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "How well the samples of a project fulfil an ENA sample checklist. Computed on request, nothing is stored.")
public record EnaReadinessReport(
        String checklistId,
        String checklistName,
        int sampleCount,
        @Schema(description = "Samples without blocking problems")
        int readySampleCount,
        @Schema(description = "Average metadata completeness of all samples, 0 to 100")
        int score,
        List<Coverage> coverage,
        @Schema(description = "What to fix, blocking problems first")
        List<Action> actions,
        List<SampleResult> samples,
        @Schema(description = "Checks that could not be done")
        List<String> warnings) {

    public enum Problem { MISSING, INVALID, PLACEHOLDER }

    @Schema(description = "Filled values over all samples for one requirement level")
    public record Coverage(Requirement requirement, int filled, int total) {}

    public record Action(
            @Schema(description = "Name of the ENA field", examples = "isolate") String field,
            Requirement requirement,
            Problem problem,
            @Schema(description = "ENA would reject the affected samples") boolean blocking,
            @Schema(description = "Built-in MetaTrack sample field, null if a custom field is needed") String property,
            String hint,
            String description,
            int sampleCount,
            @Schema(description = "Names of up to three affected samples") List<String> exampleSamples) {}

    public record SampleResult(UUID id, String name, int score, boolean ready, List<String> blockingFields) {}
}
