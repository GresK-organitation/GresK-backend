package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.domain.port.out.GmailAuthorizationPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Consumer;

/** Lee y cambia las cuentas de Gmail en transacciones cortas, para que ninguna espere a Google. */
@Component
@RequiredArgsConstructor
class GmailAccounts {

    private final GmailAccountRepository accounts;
    private final GmailAuthorizationPort authorization;
    private final TransactionOperations transaction;

    /** @throws GmailNotConnectedException si no hay cuenta o Google ya no acepta el permiso */
    GmailAccount get(PromoterId promoterId) {
        GmailAccount account = accounts.findByPromoterId(promoterId).orElseThrow(GmailNotConnectedException::missing);
        if (!account.canSync()) throw GmailNotConnectedException.authorizationLost();
        return account;
    }

    /** Vacío si la promotora se ha desconectado mientras tanto. */
    Optional<GmailAccount> change(PromoterId promoterId, Consumer<GmailAccount> change) {
        return Optional.ofNullable(transaction.execute(status -> accounts.findByPromoterIdForUpdate(promoterId).map(account -> {
            change.accept(account);
            return accounts.save(account);
        }).orElse(null)));
    }

    /** Unas credenciales que todavía valen; si las renueva, las guarda. Si Google ya no las acepta, lo apunta en la cuenta. */
    GmailTokens freshTokens(GmailAccount account) {
        if (!account.getTokens().needsRefresh(Instant.now())) return account.getTokens();
        try {
            GmailTokens renewed = authorization.refresh(account.getTokens());
            change(account.getPromoterId(), current -> current.renewTokens(renewed));
            return renewed;
        } catch (GmailNotConnectedException e) {
            change(account.getPromoterId(), current -> current.failSync(GmailSyncFailure.AUTHORIZATION_LOST));
            throw e;
        }
    }
}
