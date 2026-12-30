package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.SyncMailboxesUseCase;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class SyncMailboxesService implements SyncMailboxesUseCase {

    private final GmailAccountRepository accounts;
    private final GmailSyncLauncher launcher;

    @Override
    public void execute() {
        accounts.findActive().forEach(account -> launcher.sync(account.getPromoterId()));
    }
}
