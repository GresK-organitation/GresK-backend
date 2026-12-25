package com.gresk.modules.passport.domain.model;

import com.gresk.modules.passport.domain.exception.StampAlreadyRevokedException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** El sello de un concierto al que se ha ido: uno por entrada escaneada. */
public final class Stamp {

    /** Aforo de un concierto que no lo tiene puesto: no cuenta como sala pequeña. */
    public static final int UNKNOWN_CAPACITY = Integer.MAX_VALUE;

    private final UUID id;
    private final UUID userId;
    private final UUID ticketId;
    private final UUID eventId;
    private final UUID venueId;
    private final int venueCapacity;
    private final StampArtwork artwork;
    private final Instant issuedAt;
    private StampStatus status;
    private RevocationReason revocationReason;

    private Stamp(UUID id, UUID userId, UUID ticketId, UUID eventId, UUID venueId, int venueCapacity, StampArtwork artwork, Instant issuedAt,
                  StampStatus status, RevocationReason revocationReason) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.ticketId = Objects.requireNonNull(ticketId);
        this.eventId = Objects.requireNonNull(eventId);
        this.venueId = venueId;
        this.venueCapacity = venueCapacity;
        this.artwork = Objects.requireNonNull(artwork);
        this.issuedAt = Objects.requireNonNull(issuedAt);
        this.status = Objects.requireNonNull(status);
        this.revocationReason = revocationReason;
    }

    /** @param venueId {@code null} si la sala no está en el catálogo */
    public static Stamp issue(UUID userId, UUID ticketId, UUID eventId, UUID venueId, int venueCapacity, StampArtwork artwork) {
        return new Stamp(UUID.randomUUID(), userId, ticketId, eventId, venueId, venueCapacity, artwork, Instant.now(), StampStatus.ACTIVE, null);
    }

    public static Stamp reconstitute(UUID id, UUID userId, UUID ticketId, UUID eventId, UUID venueId, int venueCapacity, StampArtwork artwork,
                                     Instant issuedAt, StampStatus status, RevocationReason revocationReason) {
        return new Stamp(id, userId, ticketId, eventId, venueId, venueCapacity, artwork, issuedAt, status, revocationReason);
    }

    public void revoke(RevocationReason reason) {
        if (!isActive()) throw new StampAlreadyRevokedException();
        status = StampStatus.REVOKED;
        revocationReason = Objects.requireNonNull(reason);
    }

    public boolean isActive() {
        return status == StampStatus.ACTIVE;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getTicketId() { return ticketId; }
    public UUID getEventId() { return eventId; }
    public UUID getVenueId() { return venueId; }
    public int getVenueCapacity() { return venueCapacity; }
    public StampArtwork getArtwork() { return artwork; }
    public Instant getIssuedAt() { return issuedAt; }
    public StampStatus getStatus() { return status; }
    public RevocationReason getRevocationReason() { return revocationReason; }
}
