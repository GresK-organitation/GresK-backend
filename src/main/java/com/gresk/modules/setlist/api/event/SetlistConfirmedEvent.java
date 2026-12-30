package com.gresk.modules.setlist.api.event;

import java.util.UUID;

/** La promotora ha dado por definitivo el setlist de su concierto. Todavía no lo escucha nadie. */
public record SetlistConfirmedEvent(UUID setlistId, UUID eventId, int songCount) {}
