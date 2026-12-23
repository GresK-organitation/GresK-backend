package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ArtistDiscoveryDetailResponse(UUID artistId, String name, String origin, List<MusicGenre> genres, String imageAssetId,
                                            String bio, double avgRating, String spotifyUrl, String bandcampUrl, SizeTier sizeTier,
                                            Integer spotifyPopularity, BigDecimal greskScore, int greskReviewCount, int greskDemandCount,
                                            int greskVerifiedAttendees, int knownByCount, UpcomingEventResponse nextEvent,
                                            RatingBreakdownResponse ratingBreakdown, List<PastEventResponse> pastEvents) {

    public record UpcomingEventResponse(UUID eventId, String title, Instant eventDate, String city, String venue) {}

    public record RatingBreakdownResponse(int reviewCount, double avgArtist, double avgSound, double avgAmbience, double avgVenue,
                                          double avgSetlist, double avgOverall) {}

    /** @param avgOverallRating {@code null} si nadie lo ha valorado */
    public record PastEventResponse(UUID eventId, String title, Instant eventDate, String city, String venue, Double avgOverallRating,
                                    int reviewCount) {}
}
