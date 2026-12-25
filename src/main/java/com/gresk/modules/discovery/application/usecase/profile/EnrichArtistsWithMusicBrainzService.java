package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.application.port.in.profile.EnrichArtistsWithMusicBrainzUseCase;
import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.MusicBrainzLookupPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/** Un artista que falla no detiene a los demás. La consulta a MusicBrainz se hace fuera de la transacción que guarda el resultado. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrichArtistsWithMusicBrainzService implements EnrichArtistsWithMusicBrainzUseCase {

    private final ArtistCatalogApi artists;
    private final ArtistDiscoveryProfileRepository profiles;
    private final MusicBrainzLookupPort musicBrainz;
    private final DiscoveryProfileUpdater updater;

    @Override
    public void execute() {
        int enriched = 0;
        for (UUID artistId : artists.findAllIds()) {
            try {
                if (enrich(ArtistId.of(artistId))) enriched++;
            } catch (RuntimeException e) {
                log.warn("No se han podido guardar los datos de MusicBrainz del artista {}", artistId, e);
            }
        }
        log.info("Añadidos los datos de MusicBrainz de {} artistas", enriched);
    }

    private boolean enrich(ArtistId artistId) {
        boolean pending = profiles.findByArtistId(artistId).filter(profile -> profile.musicBrainz() == null).isPresent();
        if (!pending) return false;
        Optional<MusicBrainzArtistInfo> info = artists.find(artistId.value()).map(ArtistProfileView::name).flatMap(musicBrainz::searchByName);
        info.ifPresent(found -> updater.addMusicBrainz(artistId, found));
        return info.isPresent();
    }
}
