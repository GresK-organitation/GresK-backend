package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetEmailThreadUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetEmailThreadService implements GetEmailThreadUseCase {

    private final OwnedEmails owned;
    private final EmailMessageRepository emails;

    @Override
    public PageResult<EmailMessage> execute(UUID emailId, UUID promoterId, PageQuery page) {
        EmailMessage email = owned.email(emailId, promoterId);
        if (!email.isInThread()) return new PageResult<>(page.page() == 0 ? List.of(email) : List.of(), page, 1);
        return emails.findThreadPage(email.getPromoterId(), email.getExternalThreadId(), page);
    }
}
