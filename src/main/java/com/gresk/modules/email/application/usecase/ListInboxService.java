package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListInboxUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ListInboxService implements ListInboxUseCase {

    private final EmailMessageRepository emails;

    @Override
    public PageResult<EmailMessage> execute(UUID promoterId, PageQuery page) {
        return emails.findPage(PromoterId.of(promoterId), page);
    }
}
