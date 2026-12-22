package com.gresk.modules.setlist.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record SetlistResponse(
        UUID eventId,
        @Schema(description = "DRAFT admite propuestas y votos; CONFIRMED está cerrado", example = "DRAFT") String status,
        @Schema(description = "De más a menos votada") List<SetlistSongResponse> songs) {}
