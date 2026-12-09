package com.gresk.modules.passport.domain.port.out;

import java.time.Instant;
import java.util.UUID;

/** Lookup de solo lectura al módulo `event` para resolver el arte del sello y validar propiedad del evento. */
public interface EventStampInfoPort {
    EventStampInfo fetch(UUID eventId);

    record EventStampInfo(UUID eventId, UUID promoterId, String eventTitle, String posterAssetId,
                           UUID venueId, String venueName, String venueCity, int capacity, Instant eventDate) {}
}
