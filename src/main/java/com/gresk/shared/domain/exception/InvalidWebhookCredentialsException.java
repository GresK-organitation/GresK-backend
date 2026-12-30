package com.gresk.shared.domain.exception;

/** La notificación de un proveedor no trae el token o la firma que la acreditan (401). No dice qué ha fallado. */
public class InvalidWebhookCredentialsException extends UnauthorizedException {

    public InvalidWebhookCredentialsException() {
        super("INVALID_WEBHOOK_CREDENTIALS", "The webhook notification is not authorized");
    }
}
