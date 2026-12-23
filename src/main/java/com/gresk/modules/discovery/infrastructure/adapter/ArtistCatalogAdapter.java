package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogInfo;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** El catálogo de artistas, leído del módulo {@code artist}. Solo consulta. */
@Component
@RequiredArgsConstructor
public class ArtistCatalogAdapter implements ArtistCatalogPort {

    private final ArtistCatalogApi artists;

    @Override
    public Optional<ArtistCatalogInfo> findById(ArtistId artistId) {
        return artists.find(artistId.value()).map(ArtistCatalogAdapter::toInfo);
    }

    @Override
    public List<ArtistId> findAllArtistIds() {
        return artists.findAllIds().stream().map(ArtistId::of).toList();
    }

    private static ArtistCatalogInfo toInfo(ArtistProfileView artist) {
        return new ArtistCatalogInfo(artist.id().toString(), artist.name(), artist.origin(),
                artist.genres().stream().map(MusicGenre::name).toList(),
                artist.imageAssetId() == null ? "" : artist.imageAssetId(), artist.bio(), artist.avgRating(),
                artist.spotifyArtistId(), artist.spotifyUrl(), null, artist.createdAt());
    }
}
