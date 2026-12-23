package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingAttachment;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class PromoterMailboxApiService implements PromoterMailboxApi {

    private final EmailSenderPort sender;

    @Override
    public void send(UUID promoterId, String to, String subject, String body, List<MailAttachment> attachments) {
        sender.send(new OutgoingEmail(PromoterId.of(promoterId), to, subject, body, null, null, null, attachments.stream()
                .map(file -> new OutgoingAttachment(file.filename(), file.mimeType(), file.content())).toList()));
    }
}
