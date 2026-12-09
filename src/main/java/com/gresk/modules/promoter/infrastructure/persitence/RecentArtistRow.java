package com.gresk.modules.promoter.infrastructure.persitence;

import java.util.UUID;

/** Spring Data interface projection. Method names deben coincidir con los alias SQL. */
public interface RecentArtistRow {
    UUID   getArtistId();
    String getName();
    String getImageAssetId();
}
