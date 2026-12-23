package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.discovery.domain.port.out.ArtistPopularitySnapshotPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** La última popularidad de Spotify que ha medido el módulo {@code artist}. Discovery no llama a Spotify para esto. */
@Component
@RequiredArgsConstructor
public class ArtistPopularityAdapter implements ArtistPopularitySnapshotPort {

    private final ArtistCatalogApi artists;

    @Override
    public Optional<Integer> findLatestPopularity(ArtistId artistId) {
        return artists.findLatestPopularity(artistId.value());
    }
}
