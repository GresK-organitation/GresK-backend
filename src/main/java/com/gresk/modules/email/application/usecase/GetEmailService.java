package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetEmailService implements GetEmailUseCase {

    private final OwnedEmails owned;

    @Override
    public EmailMessage execute(UUID emailId, UUID promoterId) {
        return owned.email(emailId, promoterId);
    }
}
