package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.IngestEmailCommand;
import com.gresk.modules.email.application.event.EmailReceivedEvent;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.LinkStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ingesta de un correo entrante: deduplica por message_id_external,
 * persiste en estado PENDING y publica el evento que dispara el
 * procesamiento asíncrono (pipeline de clasificación).
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IngestEmailUseCase {

    private final EmailMessageRepositoryPort repository;
    private final ApplicationEventPublisher  eventPublisher;

    public EmailMessage execute(IngestEmailCommand cmd) {

        // Deduplicación: un reintento de ingesta con el mismo id externo es un no-op
        if (repository.existsByExternalMessageId(cmd.externalMessageId())) {
            log.debug("Email {} already ingested, skipping", cmd.externalMessageId());
            return repository.findByExternalMessageId(cmd.externalMessageId()).orElseThrow();
        }

        if (cmd.outbound()) {
            return ingestSent(cmd);
        }

        EmailMessage received = EmailMessage.receive(
                PromoterId.of(cmd.promoterId()),
                cmd.externalMessageId(),
                cmd.externalThreadId(),
                cmd.fromAddress(),
                cmd.fromName(),
                cmd.toAddresses(),
                cmd.subject(),
                cmd.bodyText(),
                cmd.bodyHtml(),
                cmd.rawHeadersJson(),
                cmd.receivedAt()
        );
        received.declareAttachmentNames(cmd.attachmentNames());
        EmailMessage saved = repository.save(received);

        eventPublisher.publishEvent(new EmailReceivedEvent(saved.getId().value()));
        return saved;
    }

    /**
     * Mensaje enviado por la promotora (desde Gmail o desde la app): se guarda para completar la
     * conversación, heredando el vínculo del hilo, y no entra al pipeline de IA.
     */
    private EmailMessage ingestSent(IngestEmailCommand cmd) {
        PromoterId promoter = PromoterId.of(cmd.promoterId());
        EmailMessage sent = EmailMessage.sent(promoter, cmd.externalMessageId(), cmd.externalThreadId(),
                cmd.fromAddress(), cmd.fromName(), cmd.toAddresses(), cmd.subject(),
                cmd.bodyText(), cmd.bodyHtml(), cmd.rawHeadersJson(), cmd.receivedAt());
        sent.declareAttachmentNames(cmd.attachmentNames());

        repository.findByThread(promoter, cmd.externalThreadId()).stream()
                .filter(m -> m.getLinkStatus() != LinkStatus.UNASSIGNED)
                .reduce((first, second) -> second) // el más reciente: findByThread ordena ascendente
                .ifPresent(mate -> {
                    if (mate.getLinkStatus() == LinkStatus.GENERAL) sent.markGeneral();
                    else if (mate.getShowId() != null) sent.linkToShow(mate.getShowId(), mate.getEventId());
                    else if (mate.getEventId() != null) sent.linkToEvent(mate.getEventId());
                });
        EmailMessage saved = repository.save(sent);
        if (saved.getExternalThreadId() != null && !saved.getExternalThreadId().isBlank()) {
            eventPublisher.publishEvent(new com.gresk.modules.email.application.event.ThreadActivityEvent(
                    promoter.value(), saved.getExternalThreadId()));
        }
        return saved;
    }
}
