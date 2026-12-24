package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Estado de la negociación del hilo al que pertenece un email (comprueba que es de la promotora). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEmailNegotiationUseCase {

    private final GetEmailDetailUseCase     getEmailDetail;
    private final ThreadNegotiationRepository repository;

    public Optional<ThreadNegotiation> execute(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        if (email.getExternalThreadId() == null) return Optional.empty();
        return repository.findByThread(email.getPromoterId(), email.getExternalThreadId());
    }
}
