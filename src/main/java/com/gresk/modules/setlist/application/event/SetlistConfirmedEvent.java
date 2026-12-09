package com.gresk.modules.setlist.application.event;

import java.util.UUID;

/** Alimenta la proyección de lectura que consume el dashboard B2B de la promotora. */
public record SetlistConfirmedEvent(UUID setlistId, UUID eventId, int songCount) {}
