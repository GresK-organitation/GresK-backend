package com.gresk.modules.email.infrastructure.scheduling;

import com.gresk.modules.email.application.port.in.RecoverPendingWorkUseCase;
import com.gresk.modules.email.application.port.in.RenewGmailWatchesUseCase;
import com.gresk.modules.email.application.port.in.SyncMailboxesUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailScheduler {

    private final RecoverPendingWorkUseCase recoverPendingWork;
    private final SyncMailboxesUseCase syncMailboxes;
    private final RenewGmailWatchesUseCase renewWatches;

    /** Cada 30 segundos. Es idempotente: cada correo se reserva antes de clasificarlo. */
    @Scheduled(fixedDelay = 30_000)
    @SchedulerLock(name = "email-recover-pending", lockAtLeastFor = "PT15S", lockAtMostFor = "PT10M")
    public void recoverPending() {
        recoverPendingWork.execute();
    }

    /** Cada 15 minutos. Es idempotente: cada buzón sigue desde donde se quedó y un mensaje repetido no se guarda dos veces. */
    @Scheduled(fixedDelay = 900_000)
    @SchedulerLock(name = "email-poll-mailboxes", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void syncAll() {
        syncMailboxes.execute();
    }

    /** Cada 6 horas. Es idempotente: solo toca los avisos que faltan o caducan en dos días. */
    @Scheduled(fixedDelay = 21_600_000)
    @SchedulerLock(name = "email-renew-watches", lockAtLeastFor = "PT30M", lockAtMostFor = "PT1H")
    public void renewWatches() {
        renewWatches.execute();
    }
}
