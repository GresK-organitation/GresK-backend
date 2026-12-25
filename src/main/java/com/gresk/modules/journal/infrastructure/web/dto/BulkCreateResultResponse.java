package com.gresk.modules.journal.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record BulkCreateResultResponse(List<JournalEntryResponse> created, List<Failure> failures) {

    public record Failure(@Schema(description = "Posición en la petición, desde 0") int index,
                          @Schema(example = "Indica el artista") String reason) {}
}
