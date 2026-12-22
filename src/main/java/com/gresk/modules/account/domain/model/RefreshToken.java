package com.gresk.modules.account.domain.model;

import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.AccountId;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Sesión de una cuenta en un dispositivo. Cada uso la sustituye por otra de la misma familia ({@link #rotate}),
 * así que un token ya usado que vuelve a aparecer indica que alguien lo ha copiado.
 *
 * <p>Solo se guarda el hash. El valor en claro existe una vez, en {@link Issued}, para mandarlo en la cookie.
 */
public record RefreshToken(
        UUID id,
        AccountId accountId,
        String tokenHash,
        UUID familyId,
        Instant expiresAt,
        Instant revokedAt,
        Instant createdAt,
        Instant lastUsedAt,
        String userAgent) {

    private static final int TOKEN_BYTES = 32;
    private static final int MAX_USER_AGENT = 255;
    private static final SecureRandom RANDOM = new SecureRandom();

    public RefreshToken {
        userAgent = clean(userAgent);
    }

    /** Un token recién creado y su valor en claro. */
    public record Issued(RefreshToken token, String rawValue) {
        @Override
        public String toString() {
            return "Issued[token=" + token.id() + "]";
        }
    }

    /** Primer token de una familia: se acaba de iniciar sesión. */
    public static Issued open(AccountId accountId, String userAgent, Instant now, Duration ttl) {
        return issue(accountId, UUID.randomUUID(), userAgent, now, ttl);
    }

    /** El que sustituye a este. Quien llama tiene que guardar también {@link #usedAt} de este. */
    public Issued rotate(String userAgent, Instant now, Duration ttl) {
        return issue(accountId, familyId, userAgent, now, ttl);
    }

    /** Este mismo token, ya gastado. */
    public RefreshToken usedAt(Instant now) {
        return new RefreshToken(id, accountId, tokenHash, familyId, expiresAt, now, createdAt, now, userAgent);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    private static Issued issue(AccountId accountId, UUID familyId, String userAgent, Instant now, Duration ttl) {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new Issued(new RefreshToken(UUID.randomUUID(), accountId, Secrets.sha256(raw), familyId,
                now.plus(ttl), null, now, null, userAgent), raw);
    }

    private static String clean(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) return null;
        String text = userAgent.replaceAll("\\p{Cntrl}", "").strip();
        return text.length() > MAX_USER_AGENT ? text.substring(0, MAX_USER_AGENT) : text;
    }
}
