package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.SyncRecentEmailsUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class SyncRecentEmailsService implements SyncRecentEmailsUseCase {

    static final int MAX = 100;

    private final GmailAccounts accounts;
    private final GmailMailboxPort mailbox;
    private final GmailMessageImporter importer;

    @Override
    public int execute(UUID promoterId, int max) {
        GmailAccount account = accounts.get(PromoterId.of(promoterId));
        if (account.getLabel() == null) return 0;
        GmailTokens tokens = accounts.freshTokens(account);
        List<String> recent = mailbox.recentMessageIds(tokens, account.getLabel().id(), Math.clamp(max, 1, MAX));
        return importer.importAll(account.getPromoterId(), tokens, recent).read();
    }
}
