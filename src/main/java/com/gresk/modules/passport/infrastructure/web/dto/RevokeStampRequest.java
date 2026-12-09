package com.gresk.modules.passport.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RevokeStampRequest(@NotBlank String reasonCode, String detail) {}
