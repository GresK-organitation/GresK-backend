package com.gresk.modules.account.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterPromoterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank String password,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 255) String street,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String country,
        @Size(max = 600) String description,
        Set<String> musicalGenres,
        @Size(max = 50) String phone,
        @Size(max = 255) String website
) {}
