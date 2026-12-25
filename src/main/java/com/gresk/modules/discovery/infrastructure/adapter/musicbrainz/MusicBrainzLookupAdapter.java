package com.gresk.modules.discovery.infrastructure.adapter.musicbrainz;

import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.port.out.MusicBrainzLookupPort;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzClient;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class MusicBrainzLookupAdapter implements MusicBrainzLookupPort {

    private final MusicBrainzClient musicBrainz;

    @Override
    public Optional<MusicBrainzArtistInfo> searchByName(String artistName) {
        try {
            MusicBrainzDto.ArtistSearchResponse response = musicBrainz.searchArtists(artistName, 1);
            if (response == null || response.artists() == null) return Optional.empty();
            return response.artists().stream().findFirst().map(MusicBrainzLookupAdapter::toInfo);
        } catch (RuntimeException e) {
            log.warn("No se ha podido buscar un artista en MusicBrainz", e);
            return Optional.empty();
        }
    }

    private static MusicBrainzArtistInfo toInfo(MusicBrainzDto.ArtistResult artist) {
        return new MusicBrainzArtistInfo(artist.id(), artist.country(), artist.area() == null ? null : artist.area().name(),
                beginYear(artist.lifeSpan()));
    }

    /** MusicBrainz da la fecha con la precisión que tenga: «1998», «1998-05» o «1998-05-12». */
    private static Integer beginYear(MusicBrainzDto.LifeSpan lifeSpan) {
        if (lifeSpan == null || lifeSpan.begin() == null || !lifeSpan.begin().matches("\\d{4}(-.*)?")) return null;
        return Integer.valueOf(lifeSpan.begin().substring(0, 4));
    }
}
