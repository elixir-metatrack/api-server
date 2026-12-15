package no.metatrack.server.ena.readiness;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The bundled ENA sample checklists, see src/main/resources/ena-checklists/README.md. */
@ApplicationScoped
public class EnaChecklistCatalog {
    private static final Map<String, String> NAMES = new LinkedHashMap<>();

    static {
        NAMES.put("ERC000011", "ENA default");
        NAMES.put("ERC000028", "Prokaryotic pathogen, minimal");
        NAMES.put("ERC000029", "Global Microbial Identifier (GMI)");
        NAMES.put("ERC000032", "Influenza virus");
        NAMES.put("ERC000033", "Virus pathogen");
    }

    // Part of every ENA sample record, not of the checklist itself.
    private static final Set<String> SAMPLE_RECORD_FIELDS = Set.of(
            "alias", "title", "taxon_id", "scientific_name", "common_name", "sample_description");

    private final Map<String, EnaChecklist> checklists = new LinkedHashMap<>();

    public EnaChecklistCatalog(ObjectMapper mapper) {
        NAMES.forEach((id, name) -> checklists.put(id, load(mapper, id, name)));
    }

    public Collection<EnaChecklist> all() {
        return checklists.values();
    }

    public EnaChecklist get(String id) {
        EnaChecklist checklist = checklists.get(id);
        if (checklist == null) throw new BadRequestException("Unknown checklist. Use one of " + checklists.keySet());
        return checklist;
    }

    private static EnaChecklist load(ObjectMapper mapper, String id, String name) {
        try (InputStream file = EnaChecklistCatalog.class.getResourceAsStream("/ena-checklists/" + id + ".json")) {
            List<EnaChecklist.Field> fields = mapper.readValue(file, Template.class).sample().fields().stream()
                    .filter(field -> !SAMPLE_RECORD_FIELDS.contains(field.name()))
                    .toList();
            return new EnaChecklist(id, name, fields);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read checklist " + id, exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Template(Section sample) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Section(List<EnaChecklist.Field> fields) {}
}
