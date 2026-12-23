package com.gresk.modules.discovery.infrastructure.web.dto;

import java.math.BigDecimal;

public record NearbyArtistResponse(
        String artistId,
        String artistName,
        String imageAssetId,
        String sizeTier,
        String eventId,
        String eventTitle,
        String venueName,
        String eventDate,
        BigDecimal price,
        int distanceMeters,
        LinkedTrackResponse linkedTrack
) {
    public record LinkedTrackResponse(String trackTitle, String previewUrl, boolean playable) {}
}
