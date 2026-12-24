package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.DraftReplyNotFoundException;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.util.UUID;
import java.util.function.Consumer;

/** Los correos y borradores de una promotora. Lo de otra es como si no existiera. */
@Component
@RequiredArgsConstructor
class OwnedEmails {

    private final EmailMessageRepository emails;
    private final EmailDraftReplyRepository drafts;
    private final TransactionOperations transaction;

    EmailMessage email(UUID emailId, UUID promoterId) {
        EmailMessageId id = new EmailMessageId(emailId);
        return emails.findById(id).filter(email -> email.isOwnedBy(PromoterId.of(promoterId))).orElseThrow(() -> new EmailMessageNotFoundException(id));
    }

    /** Bloqueado hasta el final de la transacción. */
    EmailMessage emailForUpdate(UUID emailId, UUID promoterId) {
        EmailMessageId id = new EmailMessageId(emailId);
        return emails.findByIdForUpdate(id).filter(email -> email.isOwnedBy(PromoterId.of(promoterId)))
                .orElseThrow(() -> new EmailMessageNotFoundException(id));
    }

    EmailDraftReply draft(UUID draftId, UUID promoterId) {
        EmailDraftReplyId id = new EmailDraftReplyId(draftId);
        return drafts.findById(id).filter(draft -> draft.isOwnedBy(PromoterId.of(promoterId))).orElseThrow(() -> new DraftReplyNotFoundException(id));
    }

    /** Lo cambia en una transacción corta y con el borrador bloqueado, para que dos aprobaciones a la vez no lo envíen dos veces. */
    EmailDraftReply changeDraft(UUID draftId, UUID promoterId, Consumer<EmailDraftReply> change) {
        EmailDraftReplyId id = new EmailDraftReplyId(draftId);
        return transaction.execute(status -> {
            EmailDraftReply draft = drafts.findByIdForUpdate(id).filter(found -> found.isOwnedBy(PromoterId.of(promoterId)))
                    .orElseThrow(() -> new DraftReplyNotFoundException(id));
            change.accept(draft);
            return drafts.save(draft);
        });
    }
}
