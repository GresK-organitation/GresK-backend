package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** El Gmail desde el que envía una promotora. */
@Component
@RequiredArgsConstructor
class PromoterMailbox implements PromoterMailboxApi {

    private final GmailAccounts accounts;
    private final EmailSenderPort sender;

    @Override
    public void send(UUID promoterId, String to, String subject, String body, List<MailAttachment> attachments) {
        send(PromoterId.of(promoterId), new OutgoingEmail(to, subject, body, null, null, null, attachments.stream()
                .map(file -> new FileUpload(file.filename(), file.mimeType(), file.content())).toList()));
    }

    Sent send(PromoterId promoterId, OutgoingEmail email) {
        GmailAccount account = accounts.get(promoterId);
        EmailSenderPort.SentEmail sent = sender.send(accounts.freshTokens(account), account.getGmailAddress(), email);
        return new Sent(email, account.getGmailAddress(), sent);
    }

    /** Lo que se ha enviado, desde qué dirección y lo que Gmail le ha asignado. */
    record Sent(OutgoingEmail email, String from, EmailSenderPort.SentEmail result) {}
}
