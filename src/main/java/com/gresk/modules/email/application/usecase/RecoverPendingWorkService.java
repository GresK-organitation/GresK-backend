package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.event.EmailReceivedEvent;
import com.gresk.modules.email.application.port.in.RecoverPendingWorkUseCase;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
class RecoverPendingWorkService implements RecoverPendingWorkUseCase {

    /** Pocos cada vez: el trabajo se hace en segundo plano y la próxima pasada sigue con el resto. */
    private static final int BATCH = 50;

    private final EmailMessageRepository emails;
    private final EmailDraftReplyRepository drafts;
    private final ApplicationEventPublisher events;

    @Override
    public void execute() {
        Instant now = Instant.now();
        Instant stuckBefore = now.minus(EmailMessage.PROCESSING_LEASE);
        emails.findToProcess(now, stuckBefore, BATCH).forEach(id -> events.publishEvent(new EmailReceivedEvent(id.value())));
        for (EmailDraftReplyId id : drafts.findApprovedBefore(stuckBefore)) {
            drafts.findByIdForUpdate(id).filter(draft -> draft.getStatus() == DraftReplyStatus.APPROVED).ifPresent(draft -> {
                log.warn("El borrador {} se aprobó y no consta que se enviara: vuelve a revisión", id);
                draft.returnToReview();
                drafts.save(draft);
            });
        }
    }
}
