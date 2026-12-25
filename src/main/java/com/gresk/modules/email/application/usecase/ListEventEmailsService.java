package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListEventEmailsUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.event.api.EventApi;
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
class ListEventEmailsService implements ListEventEmailsUseCase {

    private final EmailMessageRepository emails;
    private final EventApi events;

    @Override
    public PageResult<EmailMessage> execute(UUID eventId, UUID promoterId, PageQuery page) {
        events.getOwned(eventId, promoterId);
        return emails.findPageByEvent(eventId, PromoterId.of(promoterId), page);
    }
}
