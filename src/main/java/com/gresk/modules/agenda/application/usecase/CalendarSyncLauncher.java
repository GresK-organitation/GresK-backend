package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.SyncCalendarCommand;
import com.gresk.modules.agenda.application.port.in.SyncCalendarUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/** Sincroniza un calendario sin hacer esperar a quien lo pide. Es otra clase porque {@code @Async} va por el proxy. */
@Component
@RequiredArgsConstructor
class CalendarSyncLauncher {

    private final SyncCalendarUseCase syncCalendar;

    @Async
    public void launch(SyncCalendarCommand command) {
        syncCalendar.execute(command);
    }
}
