package com.gresk.shared.infrastructure.logging;

import com.gresk.shared.domain.Secrets;
import org.slf4j.MDC;

/**
 * Quién hace la petición, para el log. No se escribe el id de la cuenta, sino los primeros 16 caracteres de su SHA-256: sirve para seguir a una
 * persona por los logs sin saber quién es. Quien tiene acceso a la base de datos puede calcularlo ({@code docs/observability.md}).
 */
public final class LogContext {

    public static final String USER = "user";

    private static final int LENGTH = 16;

    private LogContext() {}

    /** Se borra solo al terminar la petición, en {@code TraceIdFilter}. */
    public static void setUser(String accountId) {
        MDC.put(USER, pseudonym(accountId));
    }

    static String pseudonym(String accountId) {
        return Secrets.sha256(accountId).substring(0, LENGTH);
    }
}
