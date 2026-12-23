package com.gresk.modules.discovery.application.usecase.nearby;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.application.port.in.nearby.SearchNearbyArtistsUseCase;
import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;
import com.gresk.modules.discovery.domain.port.out.ArtistLinkedTrackPort;
import com.gresk.modules.discovery.domain.port.out.NearbyEventPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Sin transacción: pregunta a Spotify y no debe retener una conexión mientras espera. */
@Service
@RequiredArgsConstructor
public class SearchNearbyArtistsService implements SearchNearbyArtistsUseCase {

    private static final int MAX_WIDENINGS = 2;

    private final NearbyEventPort events;
    private final ArtistLinkedTrackPort tracks;

    @Override
    public NearbyArtistsResult execute(NearbyFilters filters) {
        NearbyFilters current = filters;
        List<NearbyEvent> nearby = events.findNearby(current);
        for (int widenings = 0; nearby.isEmpty() && widenings < MAX_WIDENINGS; widenings++) {
            current = current.widened();
            nearby = events.findNearby(current);
        }
        Set<String> spotifyIds = nearby.stream().map(NearbyEvent::spotifyArtistId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, LinkedTrack> trackByArtist = tracks.findTopTracks(spotifyIds);
        List<NearbyArtistsResult.NearbyArtist> results = nearby.stream().map(event -> new NearbyArtistsResult.NearbyArtist(event,
                event.spotifyArtistId() == null ? null : trackByArtist.get(event.spotifyArtistId()))).toList();
        return new NearbyArtistsResult(results, current != filters);
    }
}
