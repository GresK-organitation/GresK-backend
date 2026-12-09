package com.gresk.modules.promoter.infrastructure.persitence;

import java.util.UUID;

/** Spring Data interface projection. Method names deben coincidir con los alias SQL. */
public interface CityDemandLeadRow {
    UUID getArtistId();
    String getArtistName();
    String getImageAssetId();
    String getCitySlug();
    String getCityDisplayName();
    long getActiveCount();
    long getVerifiedAttendeeCount();
}
