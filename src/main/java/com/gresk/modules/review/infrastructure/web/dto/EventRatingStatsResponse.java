package com.gresk.modules.review.infrastructure.web.dto;

public record EventRatingStatsResponse(int reviewCount, double avgOverallRating, double avgArtistRating, double avgSoundRating,
                                       double avgAmbienceRating, double avgVenueRating, double avgSetlistRating) {}
