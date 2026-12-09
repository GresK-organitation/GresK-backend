package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.util.List;

/**
 * Envío de correos salientes desde el buzón de Gmail de la promotora, dentro del hilo original
 * cuando se trata de una respuesta.
 */
public interface EmailSenderPort {

    SentEmail send(OutgoingEmail email);

    /**
     * @param inReplyToMessageId cabecera Message-ID RFC 5322 del correo al que se responde (puede ser null)
     * @param references         cabecera References del correo original (puede ser null)
     * @param threadId           hilo de Gmail en el que debe quedar el mensaje (puede ser null)
     * @param attachments        ficheros ya revisados (vacío si no hay)
     */
    record OutgoingEmail(PromoterId promoterId, String to, String subject, String body,
                         String threadId, String inReplyToMessageId, String references,
                         List<OutgoingAttachment> attachments) {
        public OutgoingEmail {
            attachments = attachments != null ? List.copyOf(attachments) : List.of();
        }
    }

    record OutgoingAttachment(String filename, String mimeType, byte[] content) {}

    /** Identificadores que Gmail asignó al mensaje enviado, más el remitente real usado. */
    record SentEmail(String externalMessageId, String externalThreadId,
                     String fromAddress, String messageIdHeader) {}
}
