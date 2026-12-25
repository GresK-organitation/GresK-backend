package com.gresk.modules.overview.infrastructure.web.dto;

import java.util.List;
import java.util.UUID;

public record SearchResponse(List<Hit> shows, List<Hit> artists, List<Hit> contracts, List<Hit> emails) {

    /** @param detail la sala, el origen, la contraparte o el remitente; puede ser {@code null} */
    public record Hit(UUID id, String title, String detail) {}
}
