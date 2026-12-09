package com.gresk.modules.email.domain.exception;

/** Un fichero que la promotora intenta adjuntar a una respuesta no cumple las reglas de seguridad. */
public class AttachmentRejectedException extends RuntimeException {
    public AttachmentRejectedException(String message) {
        super(message);
    }
}
