package com.gresk.modules.overview.domain.model;

import java.util.List;
import java.util.UUID;

public record SearchResults(List<Hit> shows, List<Hit> artists, List<Hit> contracts, List<Hit> emails) {

    public static final SearchResults NONE = new SearchResults(List.of(), List.of(), List.of(), List.of());

    /** @param detail lo que ayuda a distinguirlo de otro con el mismo título; puede ser {@code null} */
    public record Hit(UUID id, String title, String detail) {}
}
