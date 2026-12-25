package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.application.port.in.ProcessEmailUseCase;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.domain.port.out.EmailEntityRecordRepository;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.domain.service.DraftGenerationService;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import com.gresk.shared.domain.LinkStatus;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Reserva el correo, lo analiza sin transacción, porque la IA puede tardar, y guarda todo lo que ha salido de una vez. */
@Slf4j
@Service
@RequiredArgsConstructor
class ProcessEmailService implements ProcessEmailUseCase {

    private final EmailMessageRepository emails;
    private final EmailEntityRecordRepository entities;
    private final EmailDraftReplyRepository drafts;
    private final RiderVersions riders;
    private final ShowApi shows;
    private final EmailAnalyzer analyzer;
    private final DraftGenerationService draftGeneration;
    private final AiPolicy policy;
    private final ApplicationEventPublisher events;
    private final TransactionOperations transaction;

    @Override
    @Timed("gresk.usecase")
    public Outcome execute(UUID emailId) {
        EmailMessageId id = new EmailMessageId(emailId);
        EmailMessage email = transaction.execute(status -> reserve(id));
        if (email == null) return Outcome.SKIPPED;
        try {
            EmailAnalysis analysis = analyzer.analyze(email);
            if (analysis.failed()) {
                giveUpForNow(id, analysis.failure(), analysis.result());
                return Outcome.FAILED;
            }
            transaction.executeWithoutResult(status -> complete(id, analysis.result()));
            return Outcome.CLASSIFIED;
        } catch (RuntimeException e) {
            log.error("Error inesperado al clasificar el correo {}", id, e);
            giveUpForNow(id, ProcessingFailure.UNEXPECTED, null);
            return Outcome.FAILED;
        }
    }

    private EmailMessage reserve(EmailMessageId id) {
        EmailMessage email = lock(id);
        if (!email.startProcessing(Instant.now())) return null;
        if (email.getLink().isUnassigned() && email.isInThread()) {
            emails.findThreadLink(email.getPromoterId(), email.getExternalThreadId(), Set.of(LinkStatus.LINKED))
                    .ifPresent(link -> email.assignTo(complete(link, email.getPromoterId().value())));
        }
        return emails.save(email);
    }

    /** El hilo puede conocer solo la producción o solo el evento, si el otro se creó después. */
    private EmailLink complete(EmailLink link, UUID promoterId) {
        if (link.showId() != null && link.eventId() == null) {
            return EmailLink.toShow(link.showId(), shows.find(link.showId(), promoterId).map(ShowView::eventId).orElse(null));
        }
        if (link.showId() == null) {
            return shows.findByEvent(link.eventId(), promoterId).map(show -> EmailLink.toShow(show.id(), link.eventId())).orElse(link);
        }
        return link;
    }

    private void complete(EmailMessageId id, EmailProcessingResult result) {
        EmailMessage email = lock(id);
        email.completeProcessing(result.classification(), Instant.now());
        entities.saveAll(result.entities().stream().map(found -> EmailEntityRecord.foundIn(id, found)).toList());
        proposeRider(email, result);
        draftGeneration.draftFor(email, result).ifPresent(drafts::save);
        emails.save(email);
        if (email.isInThread()) events.publishEvent(new ThreadActivityEvent(email.getPromoterId().value(), email.getExternalThreadId()));
        log.info("Correo {} clasificado como {} por {}", id, result.classification().classification(), result.classification().source());
    }

    /** Solo si se sabe de qué evento es. No sustituye al rider del evento hasta que la promotora lo confirma. */
    private void proposeRider(EmailMessage email, EmailProcessingResult result) {
        UUID eventId = email.getLink().eventId();
        if (!result.hasRiderData() || eventId == null) return;
        riders.append(eventId, email.getPromoterId(), previous -> EmailRiderVersion.proposedByAi(eventId, previous, result.riderData(), email.getId()));
    }

    /** @param partial lo que dijeran las capas baratas; puede ser null */
    private void giveUpForNow(EmailMessageId id, ProcessingFailure failure, EmailProcessingResult partial) {
        transaction.executeWithoutResult(status -> {
            EmailMessage email = lock(id);
            if (partial != null) email.classifyProvisionally(partial.classification());
            if (failure == ProcessingFailure.AI_LIMIT_REACHED) email.postponeProcessing(failure, AiBudget.renewsAt());
            else email.failProcessing(failure, policy.maxAttempts(), Instant.now());
            emails.save(email);
        });
    }

    private EmailMessage lock(EmailMessageId id) {
        return emails.findByIdForUpdate(id).orElseThrow(() -> new EmailMessageNotFoundException(id));
    }
}
