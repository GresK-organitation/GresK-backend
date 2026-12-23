package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.dto.SyncResult;
import com.gresk.modules.agenda.application.port.in.SyncCalendarUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.SyncFailure;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.domain.port.out.CalendarEventMappingRepository;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Trae los cambios del calendario externo y lleva las entradas nuevas de los próximos 90 días. Las series no se llevan, y lo que se cambia o se
 * borra en la agenda después de llevarlo no se refleja fuera.
 *
 * <p>Las llamadas al proveedor van fuera de cualquier transacción. Si algo falla a medias, la siguiente vez se repite sin duplicar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SyncCalendarService implements SyncCalendarUseCase {

    private static final Duration PUSH_WINDOW = Duration.ofDays(90);
    private static final int MAX_PUSHED = 500;

    private final CalendarAccounts accounts;
    private final CalendarProviders providers;
    private final ExternalChangesApplier applier;
    private final AgendaEntryRepository entries;
    private final CalendarEventMappingRepository mappings;

    @Override
    public SyncResult execute(UUID accountId, UUID promoterId) {
        CalendarSyncAccount account = accounts.change(accounts.find(accountId, promoterId).getId(), found -> found.startSync(Instant.now()));
        try {
            ExternalCalendarPort calendar = providers.get(account.getProvider());
            OAuthTokenRef tokens = accounts.freshTokens(account);
            ExternalChanges changes = calendar.pull(tokens, account.getSyncToken());
            int pulled = applier.apply(account, changes);
            int pushed = push(account, calendar, tokens);
            Instant now = Instant.now();
            accounts.change(account.getId(), current -> current.finishSync(changes.nextSyncToken(), now));
            return new SyncResult(pushed, pulled, now);
        } catch (RuntimeException e) {
            accounts.change(account.getId(), current -> current.failSync(SyncFailure.of(e)));
            throw e;
        }
    }

    private int push(CalendarSyncAccount account, ExternalCalendarPort calendar, OAuthTokenRef tokens) {
        Instant now = Instant.now();
        List<AgendaEntry> missing = entries.findNotIn(account.getId(), account.getPromoterId(), new AgendaPeriod(now, now.plus(PUSH_WINDOW)), MAX_PUSHED);
        for (AgendaEntry entry : missing) {
            ExternalCalendarPort.PushedEvent pushed = calendar.push(tokens, entry);
            mappings.save(new CalendarEventMapping(account.getId(), entry.getId(), pushed.id(), pushed.version(), Instant.now(), null));
        }
        return missing.size();
    }
}
