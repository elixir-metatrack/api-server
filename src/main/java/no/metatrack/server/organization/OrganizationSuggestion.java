package no.metatrack.server.organization;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Organization from the Research Organization Registry (ROR)")
public record OrganizationSuggestion(
        @Schema(description = "ROR ID in its URL form", examples = "https://ror.org/00wge5k78")
        String rorId,

        @Schema(description = "ROR display name", examples = "UiT The Arctic University of Norway")
        String name,

        List<String> acronyms,
        String city,
        String country) {}
