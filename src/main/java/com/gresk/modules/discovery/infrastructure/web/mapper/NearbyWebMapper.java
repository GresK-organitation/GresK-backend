package com.gresk.modules.discovery.infrastructure.web.mapper;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistsResponse;
import org.springframework.stereotype.Component;

@Component
public class NearbyWebMapper {

    private static final NearbyArtistResponse.LinkedTrackResponse NO_TRACK = new NearbyArtistResponse.LinkedTrackResponse("", null, false);

    public NearbyArtistsResponse toResponse(NearbyArtistsResult result) {
        return new NearbyArtistsResponse(result.results().stream().map(NearbyWebMapper::toResponse).toList(), result.filtersWereWidened());
    }

    private static NearbyArtistResponse toResponse(NearbyArtistsResult.NearbyArtist artist) {
        NearbyEvent event = artist.event();
        LinkedTrack track = artist.track();
        return new NearbyArtistResponse(event.artistId().value(), event.artistName(), event.imageAssetId(), event.sizeTier(),
                event.eventId(), event.eventTitle(), event.venueName(), event.eventDate(), event.price(), event.distanceMeters(),
                track == null ? NO_TRACK : new NearbyArtistResponse.LinkedTrackResponse(track.title(), track.previewUrl(), true));
    }
}
