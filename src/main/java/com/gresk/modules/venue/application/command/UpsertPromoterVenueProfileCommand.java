package com.gresk.modules.venue.application.command;

import java.util.List;
import java.util.UUID;

public record UpsertPromoterVenueProfileCommand(
        UUID promoterId,
        UUID venueId,
        String contactName,
        String contactPhone,
        String contactEmail,
        String internalNotes,
        List<String> tags
) {
}
