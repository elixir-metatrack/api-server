package no.metatrack.server.ena.readiness;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import no.metatrack.server.project.Project;
import no.metatrack.server.project.ProjectRole;
import no.metatrack.server.project.ProjectRoleCheck;
import no.metatrack.server.sample.Sample;
import no.metatrack.server.sample.SampleResponse;
import no.metatrack.server.sample.SampleService;
import no.metatrack.server.sample.metadata.SampleMetadataService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Path("/api/projects/{projectId}/ena-readiness")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "ENA", description = "European Nucleotide Archive")
public class EnaReadinessController {
    @Inject
    EnaChecklistCatalog checklistCatalog;

    @Inject
    EnaReadinessService readinessService;

    @Inject
    SampleService sampleService;

    @Inject
    SampleMetadataService metadataService;

    @Inject
    ProjectRoleCheck projectRoleCheck;

    @GET
    @Authenticated
    @Operation(summary = "Check the project's samples against an ENA checklist", description = "Requires VIEWER membership. "
            + "Read-only: returns a completeness score and the steps needed to pass the checklist. "
            + "Covers sample metadata only, not experiments, runs or files.")
    @APIResponse(responseCode = "200", description = "Readiness report")
    @APIResponse(responseCode = "400", description = "Unknown checklist")
    @APIResponse(responseCode = "403", description = "Project VIEWER membership required")
    @APIResponse(responseCode = "404", description = "Project not found")
    public EnaReadinessReport checkProject(
            @PathParam("projectId") Long projectId,
            @QueryParam("checklist") @DefaultValue("ERC000011") String checklistId) {
        if (!Project.projectExists(projectId)) throw new NotFoundException("Project not found");
        if (!projectRoleCheck.isAtLeast(projectId, ProjectRole.VIEWER)) throw new ForbiddenException();

        EnaChecklist checklist = checklistCatalog.get(checklistId);
        List<Sample> samples = sampleService.getAllSamples(projectId);
        Map<UUID, Map<String, Object>> metadata = metadataService.getActiveMetadata(samples);
        return readinessService.check(checklist, samples.stream()
                .map(sample -> SampleResponse.fromEntity(sample, metadata.get(sample.id)))
                .toList());
    }
}
