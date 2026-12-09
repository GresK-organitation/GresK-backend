package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.EmailProcessingResult;
import com.gresk.modules.email.domain.model.EventContext;
import com.gresk.modules.email.domain.model.ThreadLink;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.RiderDiff;
import com.gresk.modules.email.domain.model.RiderVersionSource;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailEntityRecordRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepositoryPort;
import com.gresk.modules.email.domain.port.out.EventLinkerPort;
import com.gresk.modules.email.domain.service.DraftGenerationService;
import com.gresk.modules.email.domain.service.EmailClassificationPipeline;
import com.gresk.modules.email.domain.service.RiderVersioningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

/**
 * Procesa un correo ya ingerido: lo vincula a evento si el hilo es conocido,
 * ejecuta el pipeline híbrido de clasificación y persiste el resultado
 * (clasificación, entidades extraídas y borrador sugerido si lo hay).
 * Si el pipeline falla, el correo queda FAILED (o DEAD_LETTER al agotar
 * reintentos) para ser reprocesado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProcessEmailUseCase {

    private final EmailMessageRepositoryPort      emailRepository;
    private final EmailEntityRecordRepositoryPort entityRepository;
    private final EmailDraftReplyRepositoryPort   draftRepository;
    private final EmailRiderVersionRepositoryPort riderVersionRepository;
    private final EventLinkerPort                 eventLinker;
    private final com.gresk.shared.domain.port.out.ShowEventLookupPort showEventLookup;
    private final EmailClassificationPipeline     pipeline;
    private final DraftGenerationService          draftGenerationService;
    private final RiderVersioningService          riderVersioningService;
    private final ObjectMapper                    objectMapper;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    @Value("${gresk.email.ai.max-attempts:3}")
    private int maxAttempts;

    public void execute(UUID emailId) {
        EmailMessage email = emailRepository.findById(EmailMessageId.of(emailId))
                .orElseThrow(() -> new EmailMessageNotFoundException(EmailMessageId.of(emailId)));

        if (email.isProcessed()) {
            log.debug("Email {} already processed, skipping", emailId);
            return;
        }

        email.markProcessing();

        try {
            // Un correo nuevo sin asignar hereda el vínculo del hilo (producción y/o ficha pública)
            if (email.getLinkStatus() == LinkStatus.UNASSIGNED
                    && email.getEventId() == null && email.getShowId() == null) {
                eventLinker.findLinkForThread(email.getPromoterId(), email.getExternalThreadId())
                        .ifPresent(link -> inheritThreadLink(email, link));
            }

            boolean linked = email.getEventId() != null || email.getShowId() != null;
            EventContext context = linked
                    ? EventContext.forThread(email.getEventId(), email.getExternalThreadId())
                    : EventContext.empty();

            EmailProcessingResult result = pipeline.process(email, context);

            persistEntities(email, result);
            createRiderVersionIfPresent(email, result);
            draftGenerationService.generateFrom(email, result).ifPresent(draftRepository::save);

            email.completeProcessing(result.classification());
            publishThreadActivity(email);
            log.info("Email {} classified as {} ({}, confidence {})", emailId,
                    result.classification().classification(),
                    result.classification().source(),
                    result.classification().confidence());

        } catch (Exception e) {
            email.markFailed(maxAttempts, describe(e));
            log.error("Processing failed for email {} (attempt {}, status {}): {}", emailId,
                    email.getProcessingAttempts(), email.getProcessingStatus(), e.getMessage());
        }

        emailRepository.save(email);
    }

    /** Un mensaje nuevo ya procesado puede cambiar la negociación de su hilo. */
    private void publishThreadActivity(EmailMessage email) {
        if (email.getExternalThreadId() != null && !email.getExternalThreadId().isBlank()) {
            eventPublisher.publishEvent(new com.gresk.modules.email.application.event.ThreadActivityEvent(
                    email.getPromoterId().value(), email.getExternalThreadId()));
        }
    }

    private void inheritThreadLink(EmailMessage email, ThreadLink link) {
        UUID promoter = email.getPromoterId().value();
        if (link.showId() != null) {
            UUID eventId = link.eventId() != null ? link.eventId()
                    : showEventLookup.findShow(link.showId(), promoter)
                            .map(ShowEventLookupPort.ShowRef::linkedEventId).orElse(null);
            email.linkToShow(link.showId(), eventId);
        } else if (link.eventId() != null) {
            showEventLookup.findShowByEvent(link.eventId(), promoter)
                    .ifPresentOrElse(show -> email.linkToShow(show.showId(), link.eventId()),
                                     () -> email.linkToEvent(link.eventId()));
        }
    }

    /** Causa raíz legible para mostrarla en la revisión del correo. */
    private static String describe(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) root = root.getCause();
        String message = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
        return root.getClass().getSimpleName() + ": " + message;
    }

    /**
     * Si Claude extrajo un rider y el correo está vinculado a un evento,
     * crea la siguiente versión con su diff respecto a la anterior.
     */
    private void createRiderVersionIfPresent(EmailMessage email, EmailProcessingResult result) {
        if (!result.hasRiderData() || email.getEventId() == null) {
            return;
        }
        try {
            var latest = riderVersionRepository.findLatestByEventId(email.getEventId());

            RiderDiff diff = latest
                    .map(prev -> riderVersioningService.computeDiff(
                            parseRiderData(prev.getRiderDataJson()), result.riderData()))
                    .orElse(null);

            riderVersionRepository.save(EmailRiderVersion.create(
                    email.getEventId(),
                    riderVersioningService.nextVersionNumber(latest),
                    email.getId(),
                    objectMapper.writeValueAsString(result.riderData()),
                    diff != null ? objectMapper.writeValueAsString(diff) : null,
                    RiderVersionSource.AI,
                    null));
        } catch (Exception e) {
            // El rider no debe tumbar el procesamiento completo del email
            log.error("Could not create rider version for email {}: {}",
                    email.getId(), e.getMessage());
        }
    }

    private java.util.Map<String, Object> parseRiderData(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return java.util.Map.of();
        }
    }

    private void persistEntities(EmailMessage email, EmailProcessingResult result) {
        List<EmailEntityRecord> records = result.entities().stream()
                .map(e -> EmailEntityRecord.create(
                        email.getId(),
                        e.type(),
                        e.key(),
                        e.value(),
                        e.normalizedValueJson(),
                        BigDecimal.valueOf(e.confidence()).setScale(2, RoundingMode.HALF_UP),
                        e.sourceSnippet(),
                        e.requiresAction()))
                .toList();
        if (!records.isEmpty()) {
            entityRepository.saveAll(records);
        }
    }
}
