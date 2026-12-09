package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.event.EmailReceivedEvent;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ProcessingStatus;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Reintento manual de un correo cuyo procesado IA falló o agotó los reintentos: lo devuelve a
 * PENDING con los contadores a cero y relanza el pipeline (tras el commit, como en la ingesta).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReprocessEmailUseCase {

    private final EmailMessageRepositoryPort repository;
    private final GetEmailDetailUseCase      getEmailDetail;
    private final ApplicationEventPublisher  eventPublisher;

    public EmailMessage execute(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);

        if (email.isOutbound() || (email.getProcessingStatus() != ProcessingStatus.FAILED
                && email.getProcessingStatus() != ProcessingStatus.DEAD_LETTER)) {
            throw new InvalidEmailStateException(
                    "Solo se pueden reprocesar correos recibidos cuyo procesado falló (estado actual: "
                            + email.getProcessingStatus() + ")");
        }

        email.resetForReprocessing();
        EmailMessage saved = repository.save(email);
        eventPublisher.publishEvent(new EmailReceivedEvent(saved.getId().value()));
        return saved;
    }
}
