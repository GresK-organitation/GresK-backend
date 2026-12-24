package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.exception.EmailSendFailedException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.shared.domain.FileUpload;

import java.util.List;

/** Envía desde el Gmail de una promotora. */
public interface EmailSenderPort {

    /**
     * Llama a Gmail: fuera de una transacción. No se reintenta, para no enviarlo dos veces.
     *
     * @throws GmailNotConnectedException si el permiso ya no deja enviar
     * @throws EmailSendFailedException   si Gmail no lo acepta o no contesta
     */
    SentEmail send(GmailTokens tokens, String from, OutgoingEmail email);

    /**
     * @param threadId           hilo de Gmail en el que tiene que quedar; null si es un correo nuevo
     * @param inReplyToMessageId cabecera {@code Message-ID} del correo al que se contesta; puede ser null
     * @param references         cabecera {@code References} de ese correo; puede ser null
     */
    record OutgoingEmail(String to, String subject, String body, String threadId, String inReplyToMessageId, String references,
                         List<FileUpload> attachments) {

        public OutgoingEmail {
            attachments = List.copyOf(attachments);
        }
    }

    /** Lo que Gmail ha asignado al mensaje. */
    record SentEmail(String externalMessageId, String externalThreadId, String messageIdHeader) {}
}
