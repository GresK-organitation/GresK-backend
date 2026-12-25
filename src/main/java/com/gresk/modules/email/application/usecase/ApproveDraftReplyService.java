package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.ApproveDraftReplyCommand;
import com.gresk.modules.email.application.port.in.ApproveDraftReplyUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Aprobar, enviar y apuntar que se ha enviado son tres pasos, porque Gmail no entra en una transacción. Mientras se envía, el borrador está en
 * APPROVED y nadie más puede aprobarlo.
 */
@Slf4j
@Service
@RequiredArgsConstructor
class ApproveDraftReplyService implements ApproveDraftReplyUseCase {

    private final OwnedEmails owned;
    private final OutgoingReplies replies;

    @Override
    public EmailDraftReply execute(ApproveDraftReplyCommand command) {
        UUID draftId = command.draftId();
        UUID promoterId = command.promoterId();
        EmailDraftReply draft = owned.changeDraft(draftId, promoterId, found -> found.approve(command.editedBody()));
        EmailMessage original = owned.email(draft.getEmailId().value(), promoterId);
        PromoterMailbox.Sent sent = send(draft, original);
        EmailDraftReply done = owned.changeDraft(draftId, promoterId, EmailDraftReply::markSent);
        try {
            replies.record(original, sent);
        } catch (RuntimeException e) {
            // Ya ha salido: la próxima sincronización lo trae de Gmail
            log.error("El borrador {} se ha enviado, pero no se ha podido guardar en la conversación", draftId, e);
        }
        return done;
    }

    private PromoterMailbox.Sent send(EmailDraftReply draft, EmailMessage original) {
        try {
            return replies.send(original, draft.getSubject(), draft.effectiveBody(), List.of());
        } catch (RuntimeException e) {
            owned.changeDraft(draft.getId().value(), draft.getPromoterId().value(), EmailDraftReply::returnToReview);
            throw e;
        }
    }
}
