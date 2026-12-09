package com.gresk.modules.tastemaker.infrastructure.web.request;

import jakarta.validation.constraints.NotBlank;

public record InviteTastemakerRequest(
        @NotBlank(message = "accountId must not be blank") String accountId,
        @NotBlank(message = "type must not be blank") String type,
        @NotBlank(message = "displayName must not be blank") String displayName,
        String bio
) {
}
