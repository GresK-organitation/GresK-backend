package com.gresk.modules.discovery.infrastructure.adapter.musicbrainz;

import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.port.out.MusicBrainzLookupPort;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzClient;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Enriquecimiento vía MusicBrainz (1 req/s obligatorio). Best-effort: si la
 * API falla o no encuentra coincidencia, el artista simplemente no se
 * enriquece — nunca bloquea el recálculo del perfil de Discovery.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MusicBrainzLookupAdapter implements MusicBrainzLookupPort {

    private final MusicBrainzClient musicBrainz;

    @Override
    public Optional<MusicBrainzArtistInfo> searchByName(String artistName) {
        MusicBrainzDto.ArtistSearchResponse response;
        try {
            response = musicBrainz.searchArtists(artistName, 1);
        } catch (Exception e) {
            log.warn("MusicBrainz lookup failed for '{}': {}", artistName, e.getMessage());
            return Optional.empty();
        }

        if (response == null || response.artists() == null || response.artists().isEmpty()) {
            return Optional.empty();
        }

        MusicBrainzDto.ArtistResult result = response.artists().get(0);
        Integer beginYear = parseBeginYear(result.lifeSpan());

        return Optional.of(new MusicBrainzArtistInfo(
                result.id(),
                result.country(),
                result.area() != null ? result.area().name() : null,
                beginYear
        ));
    }

    private Integer parseBeginYear(MusicBrainzDto.LifeSpan lifeSpan) {
        if (lifeSpan == null || lifeSpan.begin() == null || lifeSpan.begin().isBlank()) return null;
        try {
            return Integer.parseInt(lifeSpan.begin().substring(0, 4));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
