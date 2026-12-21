package com.gresk.shared.infrastructure.share;

import com.gresk.shared.domain.exception.BusinessRuleException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Enviar un documento desde el Gmail de la promotora: con el PDF adjunto, con el enlace o ambos. */
public record SendByEmailRequest(
        @NotBlank @Email String to,
        @NotBlank @Size(max = 200) String subject,
        @NotBlank @Size(max = 5000) String message,
        boolean attachPdf,
        boolean includeLink,
        Integer expiresInDays) {

    public SendByEmailRequest {
        subject = subject == null ? null : subject.replaceAll("[\\r\\n]+", " ").trim();
    }

    public void requireSomethingToSend() {
        if (!attachPdf && !includeLink) throw new BusinessRuleException("INVALID_SEND_REQUEST", "Adjunta el PDF, incluye el enlace o ambos");
    }
}
