package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.discovery.application.port.in.profile.RecalculateAllDiscoveryProfilesUseCase;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Un artista que falla no detiene a los demás. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecalculateAllDiscoveryProfilesService implements RecalculateAllDiscoveryProfilesUseCase {

    private final ArtistCatalogApi artists;
    private final DiscoveryProfileUpdater profiles;

    @Override
    public void execute() {
        int recalculated = 0;
        for (UUID artistId : artists.findAllIds()) {
            try {
                profiles.recalculate(ArtistId.of(artistId));
                recalculated++;
            } catch (RuntimeException e) {
                log.warn("No se ha podido recalcular el perfil de descubrimiento del artista {}", artistId, e);
            }
        }
        log.info("Recalculados {} perfiles de descubrimiento", recalculated);
    }
}
