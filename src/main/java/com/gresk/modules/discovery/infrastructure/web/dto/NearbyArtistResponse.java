package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record NearbyArtistResponse(UUID artistId, String artistName, String imageAssetId, SizeTier sizeTier, UUID eventId,
                                   String eventTitle, String venueName, Instant eventDate, BigDecimal price, int distanceMeters,
                                   LinkedTrackResponse linkedTrack) {

    /** @param playable {@code false}, y sin título ni fragmento, si no hay ninguna canción que se pueda escuchar */
    public record LinkedTrackResponse(String trackTitle, String previewUrl, boolean playable) {}
}
