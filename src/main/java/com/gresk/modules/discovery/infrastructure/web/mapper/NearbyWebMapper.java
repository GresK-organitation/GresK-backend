package com.gresk.modules.discovery.infrastructure.web.mapper;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyArtistResult;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistsResponse;
import org.springframework.stereotype.Component;

@Component
public class NearbyWebMapper {

    public NearbyArtistsResponse toResponse(NearbyArtistsResult result) {
        return new NearbyArtistsResponse(
                result.results().stream().map(this::toResponse).toList(),
                result.filtersWereWidened());
    }

    private NearbyArtistResponse toResponse(NearbyArtistResult result) {
        return new NearbyArtistResponse(
                result.getArtistId().toString(), result.getArtistName(), result.getImageAssetId(),
                result.getSizeTier().name(), result.getEventId(), result.getEventTitle(), result.getVenueName(),
                result.getEventDate().toString(), result.getPrice(), result.getDistanceMeters(),
                toResponse(result.getLinkedTrack()));
    }

    private NearbyArtistResponse.LinkedTrackResponse toResponse(LinkedTrack track) {
        return new NearbyArtistResponse.LinkedTrackResponse(
                track.trackTitle(), track.previewUrl().orElse(null), track.isPlayable());
    }
}
