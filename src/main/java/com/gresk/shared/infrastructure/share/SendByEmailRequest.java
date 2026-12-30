package com.gresk.shared.infrastructure.share;

import com.gresk.shared.domain.share.DocumentDelivery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Enviar un documento desde el Gmail de la promotora: con el PDF adjunto, con el enlace o ambos. */
public record SendByEmailRequest(
        @Schema(example = "manager@example.com") @NotBlank @Email String to,
        @Schema(example = "Rider de la gira") @NotBlank @Size(max = 200) String subject,
        @Schema(example = "Hola, te paso el rider.") @NotBlank @Size(max = 5000) String message,
        boolean attachPdf,
        boolean includeLink,
        @Schema(description = "Validez del enlace, de 0 (sin caducidad) a 365", example = "30") Integer expiresInDays) {

    public DocumentDelivery toDelivery() {
        return new DocumentDelivery(to, subject, message, attachPdf, includeLink, expiresInDays);
    }
}
