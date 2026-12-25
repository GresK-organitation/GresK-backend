package com.gresk.shared.infrastructure.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Vuelve a entregar los eventos de dominio que nadie terminó de procesar: porque falló quien los escucha o porque la aplicación se
 * paró a medias. Los que siguen fallando se quedan en {@code event_publication} para mirarlos a mano.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventRetryJob {

    /** Con menos, quizá se está procesando todavía. */
    private static final Duration MIN_AGE = Duration.ofMinutes(10);
    private static final Duration MAX_AGE = Duration.ofDays(2);

    private final IncompleteEventPublications publications;

    /** Cada hora. Se puede repetir: quienes escuchan son idempotentes. */
    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    @SchedulerLock(name = "event-retry-incomplete", lockAtLeastFor = "PT30M", lockAtMostFor = "PT50M")
    public void retry() {
        Instant now = Instant.now();
        AtomicInteger abandoned = new AtomicInteger();
        publications.resubmitIncompletePublications(publication -> {
            Duration age = Duration.between(publication.getPublicationDate(), now);
            if (age.compareTo(MAX_AGE) > 0) {
                abandoned.incrementAndGet();
                return false;
            }
            return age.compareTo(MIN_AGE) > 0;
        });
        if (abandoned.get() > 0) {
            log.warn("{} entregas de eventos llevan más de {} días fallando y ya no se reintentan (tabla event_publication)",
                    abandoned.get(), MAX_AGE.toDays());
        }
    }
}
