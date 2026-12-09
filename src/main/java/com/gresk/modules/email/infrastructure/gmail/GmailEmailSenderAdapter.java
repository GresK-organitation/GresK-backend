package com.gresk.modules.email.infrastructure.gmail;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.gresk.modules.email.domain.exception.EmailSendFailedException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.PromoterGmailToken;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.PromoterGmailTokenRepositoryPort;
import jakarta.activation.DataHandler;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;

/**
 * Envía con la API de Gmail desde el buzón de la promotora (scope gmail.send). Al indicar
 * threadId + In-Reply-To/References, la respuesta queda en el mismo hilo para ella y para el
 * destinatario. Si falla, la excepción se propaga y quien llama revierte (el borrador no se
 * marca como enviado).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GmailEmailSenderAdapter implements EmailSenderPort {

    private static final String ME = "me";

    private final PromoterGmailTokenRepositoryPort tokenRepository;
    private final GmailApiAdapter                  gmailApiAdapter;

    @Override
    public SentEmail send(OutgoingEmail email) {
        PromoterGmailToken token = tokenRepository.findByPromoterId(email.promoterId())
                .orElseThrow(() -> new GmailNotConnectedException(
                        "Conecta tu Gmail en Emails → Ajustes para poder enviar respuestas."));

        try {
            MimeMessage mime = new MimeMessage(Session.getInstance(new Properties()));
            if (token.getGmailAddress() != null) {
                mime.setFrom(new InternetAddress(token.getGmailAddress()));
            }
            mime.setRecipients(jakarta.mail.Message.RecipientType.TO, InternetAddress.parse(email.to()));
            mime.setSubject(email.subject(), StandardCharsets.UTF_8.name());
            if (email.attachments().isEmpty()) {
                mime.setText(email.body(), StandardCharsets.UTF_8.name());
            } else {
                MimeMultipart multipart = new MimeMultipart("mixed");
                MimeBodyPart text = new MimeBodyPart();
                text.setText(email.body(), StandardCharsets.UTF_8.name());
                multipart.addBodyPart(text);
                for (OutgoingAttachment file : email.attachments()) {
                    MimeBodyPart part = new MimeBodyPart();
                    part.setDataHandler(new DataHandler(new ByteArrayDataSource(file.content(), file.mimeType())));
                    part.setFileName(file.filename());
                    part.setDisposition(MimeBodyPart.ATTACHMENT);
                    multipart.addBodyPart(part);
                }
                mime.setContent(multipart);
            }
            if (email.inReplyToMessageId() != null && !email.inReplyToMessageId().isBlank()) {
                mime.setHeader("In-Reply-To", email.inReplyToMessageId());
                String refs = email.references() != null && !email.references().isBlank()
                        ? email.references() + " " + email.inReplyToMessageId()
                        : email.inReplyToMessageId();
                mime.setHeader("References", refs);
            }
            mime.saveChanges();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            mime.writeTo(out);
            Message message = new Message()
                    .setRaw(Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray()));
            if (email.threadId() != null && !email.threadId().isBlank()) {
                message.setThreadId(email.threadId());
            }

            Gmail gmail = gmailApiAdapter.clientFor(token);
            Message sent = gmail.users().messages().send(ME, message).execute();
            log.info("Reply sent via Gmail for promoter {} (message {})",
                    email.promoterId().value(), sent.getId());
            return new SentEmail(sent.getId(), sent.getThreadId(), token.getGmailAddress(),
                    mime.getMessageID());

        } catch (GoogleJsonResponseException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                throw new GmailNotConnectedException(
                        "Tu conexión con Gmail no permite enviar. Desconéctala y vuelve a conectarla en "
                                + "Emails → Ajustes para conceder el permiso de envío.");
            }
            throw new EmailSendFailedException("Gmail no pudo enviar el mensaje: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new EmailSendFailedException("No se pudo enviar el mensaje: " + e.getMessage(), e);
        }
    }
}
