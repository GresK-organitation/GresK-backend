package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.CompleteGmailConnectionUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.domain.port.out.GmailAuthorizationPort;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.Optional;

/** El intercambio con Google va fuera de la transacción. */
@Slf4j
@Service
@RequiredArgsConstructor
class CompleteGmailConnectionService implements CompleteGmailConnectionUseCase {

    private final GmailOAuthStates states;
    private final GmailAuthorizationPort authorization;
    private final GmailMailboxPort mailbox;
    private final GmailAccountRepository accounts;
    private final GmailWatches watches;
    private final GmailSyncLauncher launcher;
    private final TransactionOperations transaction;

    @Override
    public void execute(String code, String state) {
        PromoterId promoterId = states.consume(state);
        GmailTokens tokens = authorization.exchange(code);
        GmailMailboxPort.Profile profile = mailbox.profile(tokens);
        GmailAccount account = transaction.execute(status -> save(promoterId, tokens, profile));
        log.info("Gmail conectado para la promotora {}", promoterId);
        try {
            watches.watch(account);
        } catch (DomainException e) {
            // Sin avisos se sigue leyendo cada cierto tiempo, y el trabajo de renovación lo vuelve a intentar
            log.warn("Gmail no avisará todavía a la promotora {}: {}", promoterId, e.getCode());
        }
        launcher.launch(promoterId);
    }

    private GmailAccount save(PromoterId promoterId, GmailTokens tokens, GmailMailboxPort.Profile profile) {
        Optional<GmailAccount> previous = accounts.findByPromoterIdForUpdate(promoterId).filter(account -> account.isMailbox(profile.address()));
        previous.ifPresent(account -> account.reconnect(tokens));
        return accounts.save(previous.orElseGet(() -> GmailAccount.connect(promoterId, profile.address(), tokens, profile.historyId())));
    }
}
