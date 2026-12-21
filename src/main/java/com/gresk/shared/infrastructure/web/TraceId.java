package com.gresk.shared.infrastructure.web;

import org.slf4j.MDC;

/** Identificador de la petición en curso: une la respuesta que ve el cliente con las líneas del log. */
public final class TraceId {

    public static final String MDC_KEY = "traceId";
    public static final String HEADER = "X-Trace-Id";

    private TraceId() {}

    /** El {@code traceId} del hilo actual, o {@code null} fuera de una petición. */
    public static String current() {
        return MDC.get(MDC_KEY);
    }
}
