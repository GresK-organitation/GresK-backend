package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.SyncAllCalendarsUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Por si un aviso no llega, o el entorno no puede recibirlos. */
@Service
@RequiredArgsConstructor
public class SyncAllCalendarsService implements SyncAllCalendarsUseCase {

    private final CalendarSyncAccountRepository accounts;
    private final CalendarSyncLauncher launcher;

    @Override
    public void execute() {
        for (CalendarSyncAccountId id : accounts.findSyncable()) {
            accounts.findById(id).ifPresent(account -> launcher.sync(id, account.getPromoterId()));
        }
    }
}
