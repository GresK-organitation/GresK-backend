package com.gresk.modules.account.infrastructure.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Cookie del refresh token. El JavaScript no la lee ({@code HttpOnly}), solo viaja a los endpoints de sesión y
 * otra web no puede hacer que se mande en un POST ({@code SameSite=Lax}): por eso basta con ella frente a CSRF.
 */
@Component
public class RefreshTokenCookie {

    static final String NAME = "gresk_refresh";
    private static final String PATH = "/api/v1/auth";

    private final Duration ttl;
    private final boolean secure;

    /** @param secure solo se apaga para desarrollar en Safari, que no guarda cookies {@code Secure} de localhost */
    public RefreshTokenCookie(@Value("${gresk.security.refresh-token.ttl:30d}") Duration ttl,
                              @Value("${gresk.security.refresh-token.cookie-secure:true}") boolean secure) {
        this.ttl = ttl;
        this.secure = secure;
    }

    String of(String refreshToken) {
        return build(refreshToken, ttl);
    }

    String cleared() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(PATH)
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
