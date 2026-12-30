package com.gresk.modules.musicdna.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MusicDnaCardResponse(String shareToken, String imageUrl, @Schema(description = "La página pública de la carta") String shareUrl) {}
