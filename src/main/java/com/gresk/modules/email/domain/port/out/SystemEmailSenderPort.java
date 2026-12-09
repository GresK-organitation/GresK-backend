package com.gresk.modules.email.domain.port.out;

/**
 * Avisos automáticos de la plataforma (p. ej. caducidad de documentos), enviados desde la cuenta
 * SMTP de GresK. No es el canal de las respuestas de la promotora: para eso está
 * {@link EmailSenderPort}, que usa su propio Gmail.
 */
public interface SystemEmailSenderPort {
    void send(String to, String subject, String body);
}
