package com.gresk.shared.infrastructure.share;

import com.gresk.shared.domain.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Caducidad y visitas de los enlaces públicos. El token lo guarda cada documento (contrato, rider);
 * aquí va lo que se sabe de ese enlace.
 */
@Component
@RequiredArgsConstructor
public class ShareLinks {

    /** Días de validez de un enlace nuevo si no se dice otra cosa. */
    public static final int DEFAULT_DAYS = 30;

    private final ShareLinkJpaRepository repository;

    public record Info(String token, Instant expiresAt, boolean expired, int viewCount,
                       Instant firstViewedAt, Instant lastViewedAt) {
        public static Info none() {
            return new Info(null, null, false, 0, null, null);
        }
    }

    @Transactional(readOnly = true)
    public Info info(String token) {
        if (token == null) return Info.none();
        return repository.findById(token)
                .map(e -> new Info(token, e.getExpiresAt(), isPast(e.getExpiresAt()), e.getViewCount(),
                        e.getFirstViewedAt(), e.getLastViewedAt()))
                .orElseGet(() -> new Info(token, null, false, 0, null, null));
    }

    public boolean isExpired(String token) {
        return info(token).expired();
    }

    /** @param days validez desde ahora; 0 = sin caducidad */
    @Transactional
    public void expireIn(String token, int days) {
        if (days < 0 || days > 365) throw new BusinessRuleException("INVALID_SHARE_LINK", "La validez va de 0 (sin caducidad) a 365 días");
        ShareLinkEntity e = repository.findById(token).orElseGet(ShareLinkEntity::new);
        e.setToken(token);
        e.setExpiresAt(days == 0 ? null : Instant.now().plus(Duration.ofDays(days)));
        repository.save(e);
    }

    @Transactional
    public void recordView(String token) {
        repository.recordView(token, Instant.now());
    }

    @Transactional
    public void forget(String token) {
        if (token != null && repository.existsById(token)) repository.deleteById(token);
    }

    private static boolean isPast(Instant instant) {
        return instant != null && instant.isBefore(Instant.now());
    }
}
