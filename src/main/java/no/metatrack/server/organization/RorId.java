package no.metatrack.server.organization;

import jakarta.ws.rs.BadRequestException;

import java.util.regex.Pattern;

public final class RorId {
    public static final String URL_PREFIX = "https://ror.org/";

    private static final Pattern FORMAT = Pattern.compile("https://ror\\.org/0[a-hj-km-np-tv-z0-9]{6}[0-9]{2}");

    private RorId() {}

    /** Returns the ROR ID in its URL form, or null when none was given. */
    public static String normalize(String rorId) {
        if (rorId == null || rorId.isBlank()) {
            return null;
        }
        String normalized = rorId.strip();
        if (!FORMAT.matcher(normalized).matches()) {
            throw new BadRequestException("ROR ID must look like " + URL_PREFIX + "00wge5k78");
        }
        return normalized;
    }
}
