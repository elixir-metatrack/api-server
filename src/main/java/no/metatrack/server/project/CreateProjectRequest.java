package no.metatrack.server.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "New project details. The authenticated caller becomes owner; data-owning organization is required.")
public record CreateProjectRequest(
        @NotBlank
        @Schema(description = "Unique project name")
        String name,

        String description,
        @NotBlank @Size(max = 255) String dataOwningOrganization,

        @Schema(description = "ROR ID of the data-owning organization in URL form, e.g. https://ror.org/00wge5k78; omit for organizations that are not in ROR")
        String dataOwningOrganizationRorId,

        String detailedDescription,
        String comments) {}
