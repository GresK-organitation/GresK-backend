package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.services.gmail.model.Message;
import com.gresk.modules.email.domain.exception.EmailSendFailedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.shared.domain.FileUpload;
import jakarta.activation.DataHandler;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Las cabeceras {@code In-Reply-To} y {@code References} hacen que la respuesta quede en el mismo hilo también para quien la recibe. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GmailEmailSenderAdapter implements EmailSenderPort {

    private static final String ME = "me";

    private final GmailClients clients;
    private final GmailCalls google;

    @Override
    public SentEmail send(GmailTokens tokens, String from, OutgoingEmail email) {
        MimeMessage mime;
        String messageId;
        Message message;
        try {
            mime = toMime(from, email);
            messageId = mime.getMessageID();
            message = toGmail(mime, email.threadId());
        } catch (MessagingException | IOException e) {
            log.warn("No se ha podido componer el correo: {}", e.getClass().getSimpleName());
            throw new EmailSendFailedException("el destinatario o el contenido no son válidos");
        }
        try {
            Message sent = google.once(() -> clients.forTokens(tokens).users().messages().send(ME, message).execute());
            return new SentEmail(sent.getId(), sent.getThreadId(), messageId);
        } catch (GmailUnavailableException e) {
            throw new EmailSendFailedException("Gmail no está disponible");
        }
    }

    private static MimeMessage toMime(String from, OutgoingEmail email) throws MessagingException {
        MimeMessage mime = new MimeMessage(Session.getInstance(new Properties()));
        if (from != null) mime.setFrom(new InternetAddress(from));
        mime.setRecipients(jakarta.mail.Message.RecipientType.TO, InternetAddress.parse(email.to()));
        mime.setSubject(email.subject(), StandardCharsets.UTF_8.name());
        if (email.attachments().isEmpty()) mime.setText(email.body(), StandardCharsets.UTF_8.name());
        else mime.setContent(withFiles(email));
        if (email.inReplyToMessageId() != null && !email.inReplyToMessageId().isBlank()) {
            boolean hasReferences = email.references() != null && !email.references().isBlank();
            mime.setHeader("In-Reply-To", email.inReplyToMessageId());
            mime.setHeader("References", hasReferences ? email.references() + " " + email.inReplyToMessageId() : email.inReplyToMessageId());
        }
        mime.saveChanges();
        return mime;
    }

    private static MimeMultipart withFiles(OutgoingEmail email) throws MessagingException {
        MimeMultipart parts = new MimeMultipart("mixed");
        MimeBodyPart text = new MimeBodyPart();
        text.setText(email.body(), StandardCharsets.UTF_8.name());
        parts.addBodyPart(text);
        for (FileUpload file : email.attachments()) {
            String type = file.contentType() == null || file.contentType().isBlank() ? "application/octet-stream" : file.contentType();
            MimeBodyPart part = new MimeBodyPart();
            part.setDataHandler(new DataHandler(new ByteArrayDataSource(file.content(), type)));
            part.setFileName(file.filename());
            part.setDisposition(MimeBodyPart.ATTACHMENT);
            parts.addBodyPart(part);
        }
        return parts;
    }

    private static Message toGmail(MimeMessage mime, String threadId) throws MessagingException, IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        mime.writeTo(raw);
        Message message = new Message().encodeRaw(raw.toByteArray());
        return threadId == null || threadId.isBlank() ? message : message.setThreadId(threadId);
    }
}
