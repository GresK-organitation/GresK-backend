package com.gresk.modules.account.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(example = """
        {"email": "laura@example.com", "password": "noches de sala pequeña"}""")
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {}
