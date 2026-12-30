package com.gresk.modules.social.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record FollowRequestResponse(UserSummaryResponse requester, @Schema(description = "La última vez que lo pidió") Instant requestedAt) {}
