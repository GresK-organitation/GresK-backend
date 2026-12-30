package com.gresk.shared.domain.share;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.shared.domain.port.out.ShareLinkRepository;

import java.time.Duration;
import java.time.Instant;

/**
 * Crea, renueva, cuenta y revoca los enlaces públicos de cualquier {@link Shareable}. Quien lo llama abre la transacción y guarda
 * después el documento, que es donde está el token.
 */
public class ShareLinks {

    /** Días que vale un enlace nuevo si no se dice otra cosa. */
    static final int DEFAULT_DAYS = 30;
    private static final int MAX_DAYS = 365;

    private final ShareLinkRepository links;

    public ShareLinks(ShareLinkRepository links) {
        this.links = links;
    }

    /**
     * Deja el documento con un enlace que funciona. Uno caducado no revive: se cambia por otro.
     *
     * @param days validez desde ahora, 0 para que no caduque; con {@code null}, 30 días si es nuevo y la que ya tuviera si no
     */
    public String open(Shareable document, Integer days) {
        if (days != null && (days < 0 || days > MAX_DAYS)) {
            throw new BusinessRuleException("INVALID_SHARE_LINK", "La validez va de 0 (sin caducidad) a 365 días");
        }
        if (find(document).isExpired()) revoke(document);
        boolean isNew = document.getShareToken() == null;
        String token = document.generateShareToken();
        if (days != null || isNew) links.expireAt(token, expiration(days == null ? DEFAULT_DAYS : days));
        return token;
    }

    /** El enlace repartido deja de funcionar; el siguiente será otro. */
    public void revoke(Shareable document) {
        if (document.getShareToken() == null) return;
        links.delete(document.getShareToken());
        document.revokeShareToken();
    }

    /** Sin token si el documento no se ha compartido. */
    public ShareLink find(Shareable document) {
        String token = document.getShareToken();
        return token == null ? ShareLink.untracked(null) : links.find(token).orElseGet(() -> ShareLink.untracked(token));
    }

    /** Apunta una visita. {@code false} si el enlace ha caducado: entonces no hay que enseñar nada. */
    public boolean visit(Shareable document) {
        if (find(document).isExpired()) return false;
        links.recordView(document.getShareToken(), Instant.now());
        return true;
    }

    private static Instant expiration(int days) {
        return days == 0 ? null : Instant.now().plus(Duration.ofDays(days));
    }
}
