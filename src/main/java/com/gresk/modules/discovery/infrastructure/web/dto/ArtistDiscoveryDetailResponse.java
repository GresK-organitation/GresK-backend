package com.gresk.modules.discovery.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record ArtistDiscoveryDetailResponse(
        String artistId,
        String name,
        String origin,
        List<String> genres,
        String imageAssetId,
        String bio,
        double avgRating,
        String spotifyUrl,
        String bandcampUrl,
        String sizeTier,
        Integer spotifyPopularity,
        BigDecimal greskScore,
        int greskReviewCount,
        int greskDemandCount,
        int greskVerifiedAttendees,
        int knownByCount,
        UpcomingEventResponse nextEvent,
        RatingBreakdownResponse ratingBreakdown,
        List<PastEventResponse> pastEvents
) {
    public record UpcomingEventResponse(String eventId, String title, String eventDate, String city, String venue) {}

    public record RatingBreakdownResponse(
            int reviewCount, double avgArtist, double avgSound, double avgAmbience,
            double avgVenue, double avgSetlist, double avgOverall) {}

    public record PastEventResponse(
            String eventId, String title, String eventDate, String city, String venue,
            Double avgOverallRating, int reviewCount) {}
}
