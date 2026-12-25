package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.ReplyToEmailCommand;
import com.gresk.modules.email.application.port.in.ReplyToEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Sin transacción propia: el antivirus y Gmail pueden tardar. */
@Service
@RequiredArgsConstructor
class ReplyToEmailService implements ReplyToEmailUseCase {

    private final OwnedEmails owned;
    private final OutgoingReplies replies;

    @Override
    public EmailMessage execute(ReplyToEmailCommand command) {
        EmailMessage original = owned.email(command.emailId(), command.promoterId());
        return replies.record(original, replies.send(original, command.subject(), command.body(), command.files()));
    }
}
