package com.gresk.modules.email.domain.exception;

/** No se pudo generar el resumen de la negociación (IA no disponible, respuesta inválida…). */
public class NegotiationFailedException extends RuntimeException {
    public NegotiationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
