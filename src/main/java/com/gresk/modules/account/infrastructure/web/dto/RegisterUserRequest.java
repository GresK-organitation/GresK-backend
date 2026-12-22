package com.gresk.modules.account.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterUserRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank String password,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 600) String description,
        @NotBlank @Size(max = 100) String city,
        Set<String> musicGenres
) {}
