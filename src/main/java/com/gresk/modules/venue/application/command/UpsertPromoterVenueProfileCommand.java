package com.gresk.modules.venue.application.command;

import java.util.List;

public record UpsertPromoterVenueProfileCommand(
        String promoterId,
        String venueId,
        String contactName,
        String contactPhone,
        String contactEmail,
        String internalNotes,
        List<String> tags
) {
}
