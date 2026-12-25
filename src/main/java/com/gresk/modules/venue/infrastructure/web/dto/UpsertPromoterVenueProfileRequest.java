package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record UpsertPromoterVenueProfileRequest(
        @Size(max = 255) String contactName,
        @Size(max = 50) String contactPhone,
        @Email @Size(max = 255) String contactEmail,
        @Size(max = 5000) String internalNotes,
        @Size(max = 50) List<@NotBlank @Size(max = 100) String> tags
) {
    public UpsertPromoterVenueProfileCommand toCommand(UUID promoterId, UUID venueId) {
        return new UpsertPromoterVenueProfileCommand(promoterId, venueId, contactName, contactPhone, contactEmail, internalNotes, tags);
    }
}
