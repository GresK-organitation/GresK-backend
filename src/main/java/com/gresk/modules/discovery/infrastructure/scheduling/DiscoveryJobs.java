package com.gresk.modules.discovery.infrastructure.scheduling;

import com.gresk.modules.discovery.application.port.in.profile.EnrichArtistsWithMusicBrainzUseCase;
import com.gresk.modules.discovery.application.port.in.profile.RecalculateAllDiscoveryProfilesUseCase;
import com.gresk.modules.discovery.application.port.in.profile.RefreshUpcomingEventFlagsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cuándo se ponen al día los perfiles de descubrimiento. Repetir cualquiera de los tres deja el mismo resultado. */
@Component
@RequiredArgsConstructor
public class DiscoveryJobs {

    private final RecalculateAllDiscoveryProfilesUseCase recalculateProfiles;
    private final RefreshUpcomingEventFlagsUseCase refreshUpcomingEvents;
    private final EnrichArtistsWithMusicBrainzUseCase enrichWithMusicBrainz;

    /** Los martes: el ADN musical se recalcula los domingos y las métricas de Spotify, cada tres días. */
    @Scheduled(cron = "0 0 3 * * TUE", zone = "Europe/Madrid")
    @SchedulerLock(name = "discovery-recalculate-profiles", lockAtLeastFor = "PT5M", lockAtMostFor = "PT4H")
    public void recalculateProfiles() {
        recalculateProfiles.execute();
    }

    @Scheduled(cron = "0 0 6 * * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "discovery-refresh-event-flags", lockAtLeastFor = "PT5M", lockAtMostFor = "PT1H")
    public void refreshUpcomingEvents() {
        refreshUpcomingEvents.execute();
    }

    /** Dura mucho porque MusicBrainz solo admite una petición por segundo. */
    @Scheduled(cron = "0 0 4 1 * *", zone = "Europe/Madrid")
    @SchedulerLock(name = "discovery-musicbrainz-enrich", lockAtLeastFor = "PT5M", lockAtMostFor = "PT12H")
    public void enrichWithMusicBrainz() {
        enrichWithMusicBrainz.execute();
    }
}
