package com.gresk.modules.passport.api.event;

import java.util.UUID;

/** Un fan ha ganado un sello al entrar en un concierto. Hoy no lo escucha nadie. */
public record StampEarnedEvent(UUID stampId, UUID userId, UUID eventId) {}
