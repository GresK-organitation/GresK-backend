package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListGmailLabelsUseCase;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class ListGmailLabelsService implements ListGmailLabelsUseCase {

    private final GmailAccounts accounts;
    private final GmailMailboxPort mailbox;

    @Override
    public List<MailLabel> execute(UUID promoterId) {
        return mailbox.labels(accounts.freshTokens(accounts.get(PromoterId.of(promoterId))));
    }
}
