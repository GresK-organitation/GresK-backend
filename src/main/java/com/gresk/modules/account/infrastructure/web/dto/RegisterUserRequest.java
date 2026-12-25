package com.gresk.modules.account.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(example = """
        {"email": "laura@example.com", "password": "noches de sala pequeña", "name": "Laura", "description": "Siempre en primera fila",
         "city": "Barcelona", "musicGenres": ["INDIE", "ROCK"]}""")
public record RegisterUserRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank String password,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 600) String description,
        @NotBlank @Size(max = 100) String city,
        Set<String> musicGenres
) {}
