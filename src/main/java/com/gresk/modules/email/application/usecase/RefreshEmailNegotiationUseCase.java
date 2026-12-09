package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Regenera a petición de la promotora el resumen de la negociación del hilo de un email. */
@Service
@RequiredArgsConstructor
public class RefreshEmailNegotiationUseCase {

    private final GetEmailDetailUseCase    getEmailDetail;
    private final SummarizeThreadUseCase   summarizeThread;

    public ThreadNegotiation execute(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        if (email.getExternalThreadId() == null || email.getExternalThreadId().isBlank()) {
            throw new InvalidEmailStateException("Este email no pertenece a ningún hilo que resumir.");
        }
        return summarizeThread.execute(promoterId, email.getExternalThreadId(), true)
                .orElseThrow(() -> new InvalidEmailStateException("No hay mensajes que resumir en este hilo."));
    }
}
