package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.share.ShareLink;

import java.time.Instant;
import java.util.Optional;

/** Caducidad y visitas de los enlaces públicos, por token. */
public interface ShareLinkRepository {

    /** Vacío si nunca se le ha puesto caducidad ni se ha abierto. */
    Optional<ShareLink> find(String token);

    /** @param expiresAt {@code null} para que no caduque */
    void expireAt(String token, Instant expiresAt);

    void recordView(String token, Instant when);

    void delete(String token);
}
