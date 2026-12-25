package com.gresk.modules.rider.domain.model;

import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import lombok.Getter;

import java.time.Instant;

/** Aviso a la promotora de que un concierto cercano tiene cosas del rider sin confirmar. */
@Getter
public final class RiderAlert {

    private final AlertId id;
    private final PromoterId promoterId;
    private final EventId eventId;
    private final RiderId riderId;
    private final String message;
    private final Instant createdAt;
    private boolean read;

    private RiderAlert(AlertId id, PromoterId promoterId, EventId eventId, RiderId riderId, String message, boolean read, Instant createdAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.eventId = eventId;
        this.riderId = riderId;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public static RiderAlert create(PromoterId promoterId, EventRiderChecklist checklist, String eventTitle) {
        String message = "El evento \"%s\" tiene %d ítem(s) del rider sin confirmar en menos de 72h.".formatted(eventTitle, checklist.pendingCount());
        return new RiderAlert(AlertId.generate(), promoterId, checklist.getEventId(), checklist.getRiderId(), message, false, Instant.now());
    }

    public static RiderAlert reconstitute(AlertId id, PromoterId promoterId, EventId eventId, RiderId riderId, String message,
                                          boolean read, Instant createdAt) {
        return new RiderAlert(id, promoterId, eventId, riderId, message, read, createdAt);
    }

    public void markRead() {
        this.read = true;
    }
}
