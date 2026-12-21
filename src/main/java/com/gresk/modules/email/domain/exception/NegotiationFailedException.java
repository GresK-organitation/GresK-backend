package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** No se pudo generar el resumen de la negociación (IA no disponible, respuesta inválida…). */
public class NegotiationFailedException extends DomainException {
    public NegotiationFailedException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "NEGOTIATION_SUMMARY_FAILED", message, cause);
    }
}
