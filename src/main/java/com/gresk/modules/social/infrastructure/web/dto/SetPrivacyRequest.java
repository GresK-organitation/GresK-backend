package com.gresk.modules.social.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record SetPrivacyRequest(@Schema(example = "true") @NotNull Boolean isPrivate) {}
