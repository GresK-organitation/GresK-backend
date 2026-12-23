package com.gresk.shared.domain.share;

import com.gresk.shared.domain.exception.BusinessRuleException;

/**
 * Cómo se envía un documento por correo: con el PDF adjunto, con el enlace o con los dos.
 *
 * @param expiresInDays validez del enlace, como en {@link ShareLinks#open}
 */
public record DocumentDelivery(String to, String subject, String message, boolean attachPdf, boolean includeLink,
                               Integer expiresInDays) {

    public DocumentDelivery {
        if (!attachPdf && !includeLink) {
            throw new BusinessRuleException("INVALID_SEND_REQUEST", "Adjunta el PDF, incluye el enlace o ambos");
        }
        subject = subject.replaceAll("[\\r\\n]+", " ").trim();
    }
}
