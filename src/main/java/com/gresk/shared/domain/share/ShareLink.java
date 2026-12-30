package com.gresk.shared.domain.share;

import java.time.Instant;

/**
 * Lo que se sabe de un enlace público.
 *
 * @param token     {@code null} si el documento no se ha compartido
 * @param expiresAt {@code null} si no caduca
 */
public record ShareLink(String token, Instant expiresAt, int viewCount, Instant firstViewedAt, Instant lastViewedAt) {

    /** Un enlace del que aún no hay nada apuntado: funciona, no caduca y nadie lo ha abierto. */
    static ShareLink untracked(String token) {
        return new ShareLink(token, null, 0, null, null);
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }
}
