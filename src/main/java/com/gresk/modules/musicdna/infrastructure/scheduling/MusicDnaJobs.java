package com.gresk.modules.musicdna.infrastructure.scheduling;

import com.gresk.modules.musicdna.application.port.in.RecalculateActiveUsersMusicDnaUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cuándo se recalcula el ADN musical. Repetirlo solo añade otra foto igual al histórico. */
@Component
@RequiredArgsConstructor
public class MusicDnaJobs {

    private final RecalculateActiveUsersMusicDnaUseCase recalculateActiveUsers;

    @Scheduled(cron = "0 0 4 * * SUN", zone = "Europe/Madrid")
    @SchedulerLock(name = "music-dna-recalculate", lockAtLeastFor = "PT5M", lockAtMostFor = "PT4H")
    public void recalculateActiveUsers() {
        recalculateActiveUsers.execute();
    }
}
