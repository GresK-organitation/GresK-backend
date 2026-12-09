package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.application.usecase.support.NearbyArtistResultMapper;
import com.gresk.modules.discovery.application.usecase.support.WidenableNearbySearch;
import com.gresk.modules.discovery.domain.model.proximity.LinkedTrack;
import com.gresk.modules.discovery.domain.model.proximity.NearbyArtistResult;
import com.gresk.modules.discovery.domain.port.out.ArtistLinkedTrackPort;
import com.gresk.modules.discovery.domain.port.out.EventGeoQueryPort;
import com.gresk.modules.discovery.domain.port.out.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.port.out.ProximityDiscoveryFilters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Radar de proximidad: artistas con evento en vivo dentro de un radio real, con filtros
 * combinados de género/precio/fecha, cada uno vinculado a una canción reproducible.
 * Delega el reintento por ensanchado de radio en {@link WidenableNearbySearch} y el mapeo
 * fila→dominio en {@link NearbyArtistResultMapper}: este use case solo orquesta.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchNearbyArtistsUseCase {

    private final EventGeoQueryPort eventGeoQueryPort;
    private final ArtistLinkedTrackPort artistLinkedTrackPort;
    private final WidenableNearbySearch widenableNearbySearch;
    private final NearbyArtistResultMapper resultMapper;

    public NearbyArtistsResult execute(ProximityDiscoveryFilters filters) {
        WidenableNearbySearch.Result search = widenableNearbySearch.search(eventGeoQueryPort, filters);

        Set<ArtistId> artistIds = search.rows().stream().map(row -> ArtistId.of(row.artistId())).collect(Collectors.toSet());
        Map<ArtistId, LinkedTrack> linkedTracks = artistLinkedTrackPort.resolveTopTracks(artistIds);

        var results = search.rows().stream()
                .map(row -> toResult(row, linkedTracks))
                .toList();
        return new NearbyArtistsResult(results, search.widened());
    }

    private NearbyArtistResult toResult(NearbyEventGeoRow row, Map<ArtistId, LinkedTrack> linkedTracks) {
        ArtistId artistId = ArtistId.of(row.artistId());
        LinkedTrack linkedTrack = linkedTracks.getOrDefault(artistId, LinkedTrack.none());
        return resultMapper.toResult(row, linkedTrack);
    }
}
