package com.gresk.modules.email.domain.model.valueobject;

import java.time.Duration;
import java.time.Instant;

/** Credenciales de Google. En la base de datos van cifradas y no aparecen al imprimir el objeto. */
public record GmailTokens(String accessToken, String refreshToken, Instant expiresAt) {

    private static final Duration MARGIN = Duration.ofMinutes(2);

    public boolean needsRefresh(Instant now) {
        return expiresAt == null || expiresAt.minus(MARGIN).isBefore(now);
    }

    @Override
    public String toString() {
        return "GmailTokens[***]";
    }
}
