package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.DisconnectCalendarUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Primero se olvida aquí. Que el proveedor no conteste no puede impedir desconectar. */
@Slf4j
@Service
@RequiredArgsConstructor
public class DisconnectCalendarService implements DisconnectCalendarUseCase {

    private final CalendarAccounts accounts;
    private final CalendarProviders providers;

    @Override
    public void execute(UUID accountId, UUID promoterId) {
        CalendarSyncAccount before = accounts.find(accountId, promoterId);
        accounts.change(before.getId(), CalendarSyncAccount::disconnect);
        if (before.getTokens() == null) return;
        try {
            ExternalCalendarPort calendar = providers.get(before.getProvider());
            if (before.getWatchChannel() != null) calendar.stopWatching(before.getTokens(), before.getWatchChannel());
            calendar.revoke(before.getTokens());
        } catch (RuntimeException e) {
            log.warn("La cuenta de calendario {} se ha desconectado sin poder retirar el permiso en {}: {}", accountId, before.getProvider(),
                    e.getMessage());
        }
    }
}
