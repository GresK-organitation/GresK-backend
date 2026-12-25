package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class GmailWatches {

    private final GmailAccounts accounts;
    private final GmailMailboxPort mailbox;

    /** Pide a Gmail que avise durante otra semana. No hace nada si los avisos no están configurados. */
    void watch(GmailAccount account) {
        mailbox.watch(accounts.freshTokens(account))
                .ifPresent(expiresAt -> accounts.change(account.getPromoterId(), current -> current.watchedUntil(expiresAt)));
    }
}
