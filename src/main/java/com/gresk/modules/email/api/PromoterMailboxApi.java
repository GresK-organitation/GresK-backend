package com.gresk.modules.email.api;

import java.util.List;
import java.util.UUID;

/** Correos que salen del Gmail de una promotora. */
public interface PromoterMailboxApi {

    /**
     * Envía un correo nuevo. Llama a Gmail: mejor fuera de una transacción. Falla con 409 si la promotora no ha conectado su Gmail.
     *
     * @param attachments ficheros que genera la plataforma; no se revisan
     */
    void send(UUID promoterId, String to, String subject, String body, List<MailAttachment> attachments);
}
