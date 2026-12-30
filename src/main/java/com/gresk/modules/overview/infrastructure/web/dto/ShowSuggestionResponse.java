package com.gresk.modules.overview.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/** @param score de 30 a 100 */
public record ShowSuggestionResponse(UUID showId, String name, int score, @Schema(allowableValues = {"ALTA", "MEDIA"}) String confidence,
                                     @Schema(example = "[\"Menciona la sala Apolo\"]") List<String> reasons) {}
