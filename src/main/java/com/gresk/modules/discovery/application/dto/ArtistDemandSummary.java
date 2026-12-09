package com.gresk.modules.discovery.application.dto;

public record ArtistDemandSummary(String artistId, long totalActive, String myCitySlug, Long myCityActiveCount,
                                   Integer myCityRank, boolean demandedByMe) {
}
