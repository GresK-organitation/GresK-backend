package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.discovery.application.port.in.profile.RefreshUpcomingEventFlagsUseCase;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Un artista que falla no detiene a los demás. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshUpcomingEventFlagsService implements RefreshUpcomingEventFlagsUseCase {

    private final ArtistCatalogApi artists;
    private final DiscoveryProfileUpdater profiles;

    @Override
    public void execute() {
        int refreshed = 0;
        for (UUID artistId : artists.findAllIds()) {
            try {
                profiles.refreshNextConcert(ArtistId.of(artistId));
                refreshed++;
            } catch (RuntimeException e) {
                log.warn("No se ha podido actualizar el próximo concierto del artista {}", artistId, e);
            }
        }
        log.info("Revisado el próximo concierto de {} artistas", refreshed);
    }
}
