package com.gresk.modules.discovery.infrastructure.persistence;

public interface ArtistRatingBreakdownRow {
    Long getReviewCount();
    Double getAvgArtist();
    Double getAvgSound();
    Double getAvgAmbience();
    Double getAvgVenue();
    Double getAvgSetlist();
    Double getAvgOverall();
}
