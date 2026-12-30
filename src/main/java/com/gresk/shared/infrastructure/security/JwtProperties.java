package com.gresk.shared.infrastructure.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Firma y contenido de los access tokens. Se valida al arrancar: con un secreto de menos de 256 bits la
 * aplicación no arranca.
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        @DefaultValue("gresk-backend") String issuer,
        @DefaultValue("gresk-api") String audience,
        @DefaultValue("15m") Duration accessTokenTtl) {

    private static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                    "JWT_SECRET tiene que medir al menos 256 bits (32 bytes). Genera uno con: openssl rand -base64 48");
        }
        if (accessTokenTtl.isNegative() || accessTokenTtl.isZero()) {
            throw new IllegalArgumentException("JWT_ACCESS_TOKEN_TTL tiene que ser mayor que cero");
        }
    }

    public SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Sin el secreto: un record imprime todos sus campos. */
    @Override
    public String toString() {
        return "JwtProperties[issuer=" + issuer + ", audience=" + audience + ", accessTokenTtl=" + accessTokenTtl + "]";
    }
}
