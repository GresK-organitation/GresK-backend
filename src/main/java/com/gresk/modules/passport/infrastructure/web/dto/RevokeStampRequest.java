package com.gresk.modules.passport.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RevokeStampRequest(@NotBlank @Size(max = 50) String reasonCode, @Size(max = 500) String detail) {}
