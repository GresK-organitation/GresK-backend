package com.gresk.modules.artist.infrastructure.scheduling;

import com.gresk.modules.artist.application.port.in.documents.CheckDocumentExpiryUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Revisa cada mañana los documentos que están a punto de caducar. */
@Component
@RequiredArgsConstructor
public class DocumentExpiryScheduler {

    private final CheckDocumentExpiryUseCase checkDocumentExpiry;

    @Scheduled(cron = "0 0 6 * * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "artist-document-expiry", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void checkExpiringDocuments() {
        checkDocumentExpiry.execute();
    }
}
