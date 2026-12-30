package com.gresk.modules.show.application.command;

import java.util.UUID;

public record SelectVenueCommand(UUID showId, UUID promoterId, UUID venueId, String capacityConfigCode) {}
