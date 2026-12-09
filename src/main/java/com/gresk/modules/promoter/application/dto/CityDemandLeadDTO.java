package com.gresk.modules.promoter.application.dto;

public record CityDemandLeadDTO(
        String artistId,
        String artistName,
        String imageUrl,
        String citySlug,
        String cityDisplayName,
        long activeCount,
        long verifiedAttendeeCount,
        double verifiedAttendeeShare
) {}
