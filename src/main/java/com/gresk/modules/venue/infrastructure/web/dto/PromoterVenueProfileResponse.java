package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.domain.model.PromoterVenueProfile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PromoterVenueProfileResponse(UUID id, UUID venueId, String contactName, String contactPhone, String contactEmail,
                                           String internalNotes, List<String> tags, Instant createdAt, Instant updatedAt) {

    public static PromoterVenueProfileResponse from(PromoterVenueProfile profile) {
        return new PromoterVenueProfileResponse(profile.getId().value(), profile.getVenueId().value(), profile.getContactName(),
                profile.getContactPhone(), profile.getContactEmail(), profile.getInternalNotes(), profile.getTags(),
                profile.getCreatedAt(), profile.getUpdatedAt());
    }
}
