package com.gresk.modules.social.infrastructure.web.dto;

import com.gresk.modules.social.application.dto.FollowOutcome;
import io.swagger.v3.oas.annotations.media.Schema;

public record FollowResponse(
        @Schema(description = "`REQUEST_PENDING` si la cuenta es privada y tiene que aceptar", example = "FOLLOWING") FollowOutcome status) {}
