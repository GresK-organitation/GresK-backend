package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.RenewCalendarWatchesUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.shared.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class RenewCalendarWatchesService implements RenewCalendarWatchesUseCase {

    private static final Duration MARGIN = Duration.ofHours(6);

    private final CalendarSyncAccountRepository repository;
    private final CalendarAccounts accounts;
    private final CalendarProviders providers;

    @Override
    public void execute() {
        Instant limit = Instant.now().plus(MARGIN);
        for (CalendarSyncAccountId id : repository.findSyncable()) {
            try {
                repository.findById(id).filter(account -> account.canSync() && account.needsWatch(limit)).ifPresent(this::renew);
            } catch (DomainException e) {
                log.warn("No se ha podido renovar el canal de la cuenta de calendario {}: {}", id, e.getMessage());
            } catch (RuntimeException e) {
                log.error("No se ha podido renovar el canal de la cuenta de calendario {}", id, e);
            }
        }
    }

    /** Primero se abre el nuevo: entre uno y otro no se pierde ningún aviso. */
    private void renew(CalendarSyncAccount account) {
        ExternalCalendarPort calendar = providers.get(account.getProvider());
        if (!calendar.canWatch()) return;
        OAuthTokenRef tokens = accounts.freshTokens(account);
        WatchChannel channel = calendar.watch(tokens, account.getClientStateSecret());
        accounts.change(account.getId(), current -> current.watchThrough(channel));
        if (account.getWatchChannel() != null) calendar.stopWatching(tokens, account.getWatchChannel());
    }
}
