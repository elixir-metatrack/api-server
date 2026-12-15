package no.metatrack.server.ena.readiness;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/ena/checklists")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "ENA", description = "European Nucleotide Archive")
public class EnaChecklistController {
    public record ChecklistResponse(String id, String name) {}

    @Inject
    EnaChecklistCatalog checklistCatalog;

    @GET
    @Authenticated
    @Operation(summary = "List supported ENA sample checklists")
    public List<ChecklistResponse> getChecklists() {
        return checklistCatalog.all().stream()
                .map(checklist -> new ChecklistResponse(checklist.id(), checklist.name()))
                .toList();
    }
}
