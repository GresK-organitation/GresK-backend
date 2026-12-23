package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.domain.exception.CalendarAccountNotFoundException;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

/** Lee y cambia cuentas de calendario en transacciones cortas, para que ninguna espere a Google ni a Microsoft. */
@Component
@RequiredArgsConstructor
class CalendarAccounts {

    private final CalendarSyncAccountRepository accounts;
    private final CalendarProviders providers;
    private final TransactionOperations transaction;

    /** Si es de otra promotora, como si no existiera. */
    CalendarSyncAccount find(UUID accountId, UUID promoterId) {
        return accounts.findById(new CalendarSyncAccountId(accountId))
                .filter(account -> account.getPromoterId().value().equals(promoterId))
                .orElseThrow(() -> new CalendarAccountNotFoundException(accountId));
    }

    CalendarSyncAccount change(CalendarSyncAccountId id, Consumer<CalendarSyncAccount> change) {
        return transaction.execute(status -> {
            CalendarSyncAccount account = accounts.findByIdForUpdate(id).orElseThrow(() -> new CalendarAccountNotFoundException(id.value()));
            change.accept(account);
            return accounts.save(account);
        });
    }

    /** Unos tokens que todavía valen; si los renueva, los guarda. */
    OAuthTokenRef freshTokens(CalendarSyncAccount account) {
        if (!account.getTokens().needsRefresh(Instant.now())) return account.getTokens();
        OAuthTokenRef renewed = providers.get(account.getProvider()).refresh(account.getTokens());
        change(account.getId(), current -> current.renewTokens(renewed));
        return renewed;
    }
}
