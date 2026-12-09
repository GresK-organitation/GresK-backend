package com.gresk.modules.show.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record DuplicateShowRequest(@NotBlank String name) {
}
