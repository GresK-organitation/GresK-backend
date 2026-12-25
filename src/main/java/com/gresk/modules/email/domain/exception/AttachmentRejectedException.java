package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Un fichero que la promotora intenta adjuntar a una respuesta no cumple las reglas de seguridad. */
public class AttachmentRejectedException extends BusinessRuleException {
    public AttachmentRejectedException(String message) {
        super("ATTACHMENT_REJECTED", message);
    }
}
