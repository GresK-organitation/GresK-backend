package com.gresk.modules.agenda.infrastructure.scheduling;

import com.gresk.modules.agenda.application.port.in.SendRemindersUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada minuto. Repetirlo no vuelve a avisar: cada entrada queda marcada al enviarse. */
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final SendRemindersUseCase sendReminders;

    @Scheduled(fixedDelay = 60_000)
    @SchedulerLock(name = "agenda-reminder-emails", lockAtLeastFor = "PT30S", lockAtMostFor = "PT15M")
    public void sendReminders() {
        sendReminders.execute();
    }
}
