package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetEmailNegotiationUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetEmailNegotiationService implements GetEmailNegotiationUseCase {

    private final OwnedEmails owned;
    private final ThreadNegotiationRepository negotiations;

    @Override
    public Optional<ThreadNegotiation> execute(UUID emailId, UUID promoterId) {
        EmailMessage email = owned.email(emailId, promoterId);
        return email.isInThread() ? negotiations.findByThread(email.getPromoterId(), email.getExternalThreadId()) : Optional.empty();
    }
}
