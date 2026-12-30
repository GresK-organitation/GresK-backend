package com.gresk.modules.agenda.domain.model.valueobject;

import java.time.Duration;
import java.time.Instant;

/** Los tokens de una cuenta, siempre cifrados: solo los descifra el adaptador del proveedor, justo antes de usarlos. */
public record OAuthTokenRef(String accessTokenCiphertext, String refreshTokenCiphertext, Instant tokenExpiry) {

    private static final Duration MARGIN = Duration.ofMinutes(1);

    public boolean needsRefresh(Instant now) {
        return tokenExpiry == null || !tokenExpiry.isAfter(now.plus(MARGIN));
    }
}
