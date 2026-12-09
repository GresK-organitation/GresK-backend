package com.gresk.modules.passport.domain.model;

import com.gresk.modules.passport.domain.exception.StampAlreadyRevokedException;
import com.gresk.modules.passport.domain.model.valueobject.RevocationReason;
import com.gresk.modules.passport.domain.model.valueobject.StampArtwork;
import com.gresk.modules.passport.domain.model.valueobject.StampStatus;

import java.time.Instant;
import java.util.UUID;

public final class Stamp {

    private final UUID id;
    private final UUID userId;
    private final UUID ticketId;
    private final UUID eventId;
    private final UUID venueId;
    private final int venueCapacitySnapshot;
    private final StampArtwork artwork;
    private final Instant issuedAt;
    private StampStatus status;
    private RevocationReason revocationReason;

    private Stamp(UUID id, UUID userId, UUID ticketId, UUID eventId, UUID venueId,
                  int venueCapacitySnapshot, StampArtwork artwork, Instant issuedAt,
                  StampStatus status, RevocationReason revocationReason) {
        this.id = id;
        this.userId = userId;
        this.ticketId = ticketId;
        this.eventId = eventId;
        this.venueId = venueId;
        this.venueCapacitySnapshot = venueCapacitySnapshot;
        this.artwork = artwork;
        this.issuedAt = issuedAt;
        this.status = status;
        this.revocationReason = revocationReason;
    }

    /** Emitido únicamente a partir de un check-in verificado (ticket escaneado en puerta). */
    public static Stamp issue(UUID userId, UUID ticketId, UUID eventId, UUID venueId,
                               int venueCapacitySnapshot, StampArtwork artwork) {
        return new Stamp(UUID.randomUUID(), userId, ticketId, eventId, venueId,
                venueCapacitySnapshot, artwork, Instant.now(), StampStatus.ACTIVE, null);
    }

    public static Stamp reconstitute(UUID id, UUID userId, UUID ticketId, UUID eventId, UUID venueId,
                                      int venueCapacitySnapshot, StampArtwork artwork, Instant issuedAt,
                                      StampStatus status, RevocationReason revocationReason) {
        return new Stamp(id, userId, ticketId, eventId, venueId, venueCapacitySnapshot,
                artwork, issuedAt, status, revocationReason);
    }

    public void revoke(RevocationReason reason) {
        if (status == StampStatus.REVOKED) {
            throw new StampAlreadyRevokedException("El sello " + id + " ya estaba revocado");
        }
        this.status = StampStatus.REVOKED;
        this.revocationReason = reason;
    }

    public boolean isActive() { return status == StampStatus.ACTIVE; }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getTicketId() { return ticketId; }
    public UUID getEventId() { return eventId; }
    public UUID getVenueId() { return venueId; }
    public int getVenueCapacitySnapshot() { return venueCapacitySnapshot; }
    public StampArtwork getArtwork() { return artwork; }
    public Instant getIssuedAt() { return issuedAt; }
    public StampStatus getStatus() { return status; }
    public RevocationReason getRevocationReason() { return revocationReason; }
}
