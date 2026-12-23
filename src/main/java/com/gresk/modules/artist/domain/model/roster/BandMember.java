package com.gresk.modules.artist.domain.model.roster;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.Name;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Un músico de un artista, con su documentación para viajar: un documento de cada tipo como mucho. */
public final class BandMember {

    private final BandMemberId           id;
    private final ArtistId               artistId;
    private final PromoterId             promoterId;
    private final Name                   name;
    private final String                 roleInBand;    // null si no se ha indicado
    private final List<IdentityDocument> documents;
    private final boolean                active;
    private final Instant                createdAt;

    private Instant                      updatedAt;

    private BandMember(BandMemberId id, ArtistId artistId, PromoterId promoterId, Name name, String roleInBand,
                       List<IdentityDocument> documents, boolean active, Instant createdAt, Instant updatedAt) {
        this.id         = Objects.requireNonNull(id);
        this.artistId   = Objects.requireNonNull(artistId);
        this.promoterId = Objects.requireNonNull(promoterId);
        this.name       = Objects.requireNonNull(name);
        this.roleInBand = roleInBand == null || roleInBand.isBlank() ? null : roleInBand.trim();
        this.documents  = new ArrayList<>(documents);
        this.active     = active;
        this.createdAt  = Objects.requireNonNull(createdAt);
        this.updatedAt  = Objects.requireNonNull(updatedAt);
    }

    /** @param roleInBand qué toca o qué hace; {@code null} si no se sabe todavía */
    public static BandMember create(ArtistId artistId, PromoterId promoterId, Name name, String roleInBand) {
        Instant now = Instant.now();
        return new BandMember(BandMemberId.generate(), artistId, promoterId, name, roleInBand, List.of(), true, now, now);
    }

    public static BandMember reconstitute(BandMemberId id, ArtistId artistId, PromoterId promoterId, Name name, String roleInBand,
                                          List<IdentityDocument> documents, boolean active, Instant createdAt, Instant updatedAt) {
        return new BandMember(id, artistId, promoterId, name, roleInBand, documents, active, createdAt, updatedAt);
    }

    /** Añade el documento; si ya tenía uno de ese tipo, lo sustituye. */
    public void addOrRenewDocument(IdentityDocument document) {
        documents.removeIf(current -> current.type() == document.type());
        documents.add(document);
        updatedAt = Instant.now();
    }

    /** Los que caducan como tarde ese día, incluidos los ya caducados. Los que no caducan no salen. */
    public List<IdentityDocument> documentsExpiringBy(LocalDate day) {
        return documents.stream().filter(document -> document.expiryDate() != null && !document.expiryDate().isAfter(day)).toList();
    }

    public BandMemberId           getId()         { return id; }
    public ArtistId               getArtistId()   { return artistId; }
    public PromoterId             getPromoterId() { return promoterId; }
    public Name                   getName()       { return name; }
    public String                 getRoleInBand() { return roleInBand; }
    public List<IdentityDocument> getDocuments()  { return List.copyOf(documents); }
    public boolean                isActive()      { return active; }
    public Instant                getCreatedAt()  { return createdAt; }
    public Instant                getUpdatedAt()  { return updatedAt; }
}
