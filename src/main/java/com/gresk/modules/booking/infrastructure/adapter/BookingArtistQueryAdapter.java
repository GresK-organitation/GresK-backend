package com.gresk.modules.booking.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.booking.domain.port.out.BookingArtistQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Los artistas de las reservas, leídos del módulo {@code artist}. */
@Component
@RequiredArgsConstructor
public class BookingArtistQueryAdapter implements BookingArtistQueryPort {

    private final ArtistApi artists;

    @Override
    public Map<UUID, BookingArtistView> findArtistViews(Set<UUID> artistIds) {
        if (artistIds == null || artistIds.isEmpty()) return Map.of();
        return artists.findAll(artistIds).stream().collect(Collectors.toMap(ArtistView::id,
                artist -> new BookingArtistView(artist.id(), artist.name(), artist.imageAssetId())));
    }
}
