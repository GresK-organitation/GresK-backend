package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Conversación completa a la que pertenece un correo (recibidos y enviados), de más antiguo a más nuevo. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEmailThreadUseCase {

    private final EmailMessageRepositoryPort repository;
    private final GetEmailDetailUseCase      getEmailDetail;

    public List<EmailMessage> execute(UUID emailId, UUID promoterId) {
        EmailMessage email = getEmailDetail.execute(emailId, promoterId);
        List<EmailMessage> thread = repository.findByThread(email.getPromoterId(), email.getExternalThreadId());
        return thread.isEmpty() ? List.of(email) : thread;
    }
}
