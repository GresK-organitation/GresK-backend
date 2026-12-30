package com.gresk.modules.email.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EditDraftRequest(@NotBlank @Size(max = 20000) String body) {}
