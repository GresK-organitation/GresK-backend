package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.DisconnectGmailUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
class DisconnectGmailService implements DisconnectGmailUseCase {

    private final GmailAccountRepository accounts;
    private final GmailAccounts connected;
    private final GmailMailboxPort mailbox;

    @Override
    public void execute(UUID promoterId) {
        accounts.findByPromoterId(PromoterId.of(promoterId)).ifPresent(account -> {
            stopWatch(account);
            accounts.delete(account.getPromoterId());
            log.info("Gmail desconectado para la promotora {}", promoterId);
        });
    }

    /** Si Gmail no contesta se desconecta igual: los avisos que lleguen no encontrarán la cuenta y caducan solos. */
    private void stopWatch(GmailAccount account) {
        if (account.getWatchExpiresAt() == null) return;
        try {
            mailbox.stopWatch(connected.freshTokens(account));
        } catch (DomainException e) {
            log.warn("No se han podido parar los avisos de Gmail de la promotora {}: {}", account.getPromoterId(), e.getCode());
        }
    }
}
