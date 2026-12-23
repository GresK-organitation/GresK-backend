package com.gresk.modules.social.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record UserSummaryResponse(UUID id, @Schema(example = "Laura") String name, @Schema(example = "Madrid") String city, String avatarUrl) {}
