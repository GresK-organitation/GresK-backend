package com.gresk.modules.email.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailMessageRepositoryPort {
    EmailMessage           save(EmailMessage message);
    Optional<EmailMessage> findById(EmailMessageId id);
    Optional<EmailMessage> findByExternalMessageId(String externalMessageId);
    List<EmailMessage>     findByPromoterId(PromoterId promoterId);
    List<EmailMessage>     findByEventIdAndPromoterId(UUID eventId, PromoterId promoterId);
    List<EmailMessage>     findByEventIdAndPromoterId(UUID eventId, PromoterId promoterId, PageQuery page);
    /** Correos del hilo (recibidos y enviados) de la promotora, del más antiguo al más reciente. */
    List<EmailMessage>     findByThread(PromoterId promoterId, String externalThreadId);
    boolean                existsByExternalMessageId(String externalMessageId);

    /** FAILED con intentos restantes: candidatos a reintento. */
    List<EmailMessage>     findFailedWithAttemptsLessThan(int maxAttempts);

    /** FAILED con los intentos agotados: candidatos a DEAD_LETTER. */
    List<EmailMessage>     findFailedWithAttemptsAtLeast(int maxAttempts);
}
