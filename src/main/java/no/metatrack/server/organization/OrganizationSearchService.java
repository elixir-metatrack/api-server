package no.metatrack.server.organization;

import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class OrganizationSearchService {
    private static final Logger LOG = Logger.getLogger(OrganizationSearchService.class);

    private static final int MIN_QUERY_LENGTH = 2;
    private static final int MAX_QUERY_LENGTH = 100;
    private static final String ACTIVE_ONLY = "status:active";

    private final RorClient rorClient;

    public OrganizationSearchService(@RestClient RorClient rorClient) {
        this.rorClient = rorClient;
    }

    @CacheResult(cacheName = "ror-organization-search")
    public List<OrganizationSuggestion> search(String query) {
        String rorQuery = toRorQuery(query);

        RorSearchResponse response;
        try {
            response = rorClient.search(rorQuery, ACTIVE_ONLY);
        } catch (RuntimeException exception) {
            LOG.warnf(exception, "ROR organization search failed");
            throw new WebApplicationException("Organization registry is unavailable", Response.Status.BAD_GATEWAY);
        }
        if (response == null || response.items() == null) {
            return List.of();
        }
        return response.items().stream()
                .map(OrganizationSearchService::toSuggestion)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * ROR's plain {@code query} only matches whole words, which is no use while someone is still typing.
     * So every word becomes a prefix on the organization names (display name, labels, aliases, acronyms)
     * and all of them have to match: "univ trom" becomes {@code names.value:univ* AND names.value:trom*}.
     * Anything but letters and digits is dropped, since ROR treats most punctuation as query syntax.
     */
    static String toRorQuery(String query) {
        String stripped = query.strip();
        if (stripped.length() > MAX_QUERY_LENGTH) {
            throw new BadRequestException("The search query is too long");
        }
        List<String> words = Arrays.stream(stripped.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(word -> !word.isEmpty())
                .toList();
        if (words.stream().mapToInt(String::length).sum() < MIN_QUERY_LENGTH) {
            throw new BadRequestException("The search query needs at least " + MIN_QUERY_LENGTH + " letters or digits");
        }
        return words.stream()
                .map(word -> "names.value:" + word + "*")
                .collect(Collectors.joining(" AND "));
    }

    private static OrganizationSuggestion toSuggestion(RorSearchResponse.Organization organization) {
        if (organization.id() == null || organization.names() == null) {
            return null;
        }
        String name = organization.names().stream()
                .filter(candidate -> hasType(candidate, "ror_display"))
                .map(RorSearchResponse.Name::value)
                .findFirst()
                .orElse(null);
        if (name == null) {
            return null;
        }
        List<String> acronyms = organization.names().stream()
                .filter(candidate -> hasType(candidate, "acronym"))
                .map(RorSearchResponse.Name::value)
                .toList();

        RorSearchResponse.GeonamesDetails place = organization.locations() == null
                ? null
                : organization.locations().stream()
                        .map(RorSearchResponse.Location::geonamesDetails)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);

        return new OrganizationSuggestion(
                organization.id(),
                name,
                acronyms,
                place != null ? place.name() : null,
                place != null ? place.countryName() : null);
    }

    private static boolean hasType(RorSearchResponse.Name name, String type) {
        return name.types() != null && name.types().contains(type);
    }
}
