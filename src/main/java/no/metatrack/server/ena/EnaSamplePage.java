package no.metatrack.server.ena;

import java.util.List;

public record EnaSamplePage(List<EnaSampleSummary> items, int page, int size, long totalElements, long totalPages) {}
