package com.gresk.modules.account.domain.model;

public record AuthToken(String token, long expiresIn) {
    public AuthToken {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token cannot be blank");
        }
    }
}
