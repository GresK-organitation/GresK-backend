package com.gresk.shared.infrastructure.ratelimit;

/** Los límites de peticiones que hay. Cantidad y periodo, en {@code gresk.rate-limit.rules}. */
public enum RateLimit {
    LOGIN_IP,
    LOGIN_EMAIL,
    REGISTER_IP,
    REGISTER_EMAIL,
    CHECK_EMAIL_IP,
    /** Renovar y cerrar la sesión. */
    SESSION_IP,
    CARD_SHARE_IP,
    WEBHOOK_IP
}
