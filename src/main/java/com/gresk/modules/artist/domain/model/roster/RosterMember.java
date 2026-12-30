package com.gresk.modules.artist.domain.model.roster;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Objects;

/** Alguien del equipo de representación de un artista: agente, mánager, tour manager, prensa… */
public final class RosterMember {

    private final RosterMemberId id;
    private final ArtistId       artistId;
    private final PromoterId     promoterId;
    private final Instant        createdAt;

    private RosterContact        contact;
    private boolean              primary;
    private boolean              active;
    private Instant              updatedAt;

    private RosterMember(RosterMemberId id, ArtistId artistId, PromoterId promoterId, RosterContact contact, boolean primary,
                         boolean active, Instant createdAt, Instant updatedAt) {
        this.id         = Objects.requireNonNull(id);
        this.artistId   = Objects.requireNonNull(artistId);
        this.promoterId = Objects.requireNonNull(promoterId);
        this.contact    = Objects.requireNonNull(contact);
        this.primary    = primary;
        this.active     = active;
        this.createdAt  = Objects.requireNonNull(createdAt);
        this.updatedAt  = Objects.requireNonNull(updatedAt);
    }

    public static RosterMember create(ArtistId artistId, PromoterId promoterId, RosterContact contact, boolean primary) {
        Instant now = Instant.now();
        return new RosterMember(RosterMemberId.generate(), artistId, promoterId, contact, primary, true, now, now);
    }

    public static RosterMember reconstitute(RosterMemberId id, ArtistId artistId, PromoterId promoterId, RosterContact contact,
                                            boolean primary, boolean active, Instant createdAt, Instant updatedAt) {
        return new RosterMember(id, artistId, promoterId, contact, primary, active, createdAt, updatedAt);
    }

    public void update(RosterContact contact, boolean primary, boolean active) {
        this.contact = Objects.requireNonNull(contact);
        this.primary = primary;
        this.active  = active;
        updatedAt = Instant.now();
    }

    public void deactivate() {
        active = false;
        updatedAt = Instant.now();
    }

    public RosterMemberId getId()         { return id; }
    public ArtistId       getArtistId()   { return artistId; }
    public PromoterId     getPromoterId() { return promoterId; }
    public RosterContact  getContact()    { return contact; }
    public boolean        isPrimary()     { return primary; }
    public boolean        isActive()      { return active; }
    public Instant        getCreatedAt()  { return createdAt; }
    public Instant        getUpdatedAt()  { return updatedAt; }
}
