package com.gresk.modules.artist.infrastructure.scheduling;

import com.gresk.modules.artist.application.port.in.documents.CheckDocumentExpiryUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentExpiryScheduler {

    private final CheckDocumentExpiryUseCase checkDocumentExpiry;

    @Scheduled(cron = "0 0 6 * * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-document-expiry", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void checkExpiringDocuments() {
        log.info("Document expiry alert job triggered");
        checkDocumentExpiry.execute();
    }
}
