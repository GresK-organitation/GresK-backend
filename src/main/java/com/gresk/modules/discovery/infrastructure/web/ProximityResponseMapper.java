package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.domain.model.proximity.LinkedTrack;
import com.gresk.modules.discovery.domain.model.proximity.NearbyArtistResult;
import org.springframework.stereotype.Component;

@Component
public class ProximityResponseMapper {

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
