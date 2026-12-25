package com.gresk.modules.venue.domain.model;

import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Notas y contacto privados de UN promotor sobre un recinto del catálogo global {@code Venue}.
 * No confundir con la ficha técnica del recinto (compartida por todos los promotores): esto es
 * estrictamente privado de {@code promoterId}, identificado por la pareja (promoterId, venueId).
 */
public final class PromoterVenueProfile {

    private final PromoterVenueProfileId id;
    private final PromoterId             promoterId;
    private final VenueId                venueId;
    private final Instant                createdAt;

    private String       contactName;
    private String       contactPhone;
    private String       contactEmail;
    private String       internalNotes;
    private List<String> tags;
    private Instant       updatedAt;

    private PromoterVenueProfile(PromoterVenueProfileId id, PromoterId promoterId, VenueId venueId,
                                  Instant createdAt, String contactName, String contactPhone, String contactEmail,
                                  String internalNotes, List<String> tags, Instant updatedAt) {
        this.id            = id;
        this.promoterId    = promoterId;
        this.venueId       = venueId;
        this.createdAt     = createdAt;
        this.contactName   = contactName;
        this.contactPhone  = contactPhone;
        this.contactEmail  = contactEmail;
        this.internalNotes = internalNotes;
        this.tags          = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.updatedAt     = updatedAt;
    }

    public static PromoterVenueProfile create(PromoterId promoterId, VenueId venueId) {
        Instant now = Instant.now();
        return new PromoterVenueProfile(PromoterVenueProfileId.generate(), promoterId, venueId, now,
                null, null, null, null, List.of(), now);
    }

    public static PromoterVenueProfile reconstitute(PromoterVenueProfileId id, PromoterId promoterId, VenueId venueId,
                                                      Instant createdAt, String contactName, String contactPhone,
                                                      String contactEmail, String internalNotes, List<String> tags,
                                                      Instant updatedAt) {
        return new PromoterVenueProfile(id, promoterId, venueId, createdAt, contactName, contactPhone, contactEmail,
                internalNotes, tags, updatedAt);
    }

    public void updateContact(String contactName, String contactPhone, String contactEmail) {
        this.contactName  = contactName;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        touch();
    }

    public void updateNotes(String internalNotes) {
        this.internalNotes = internalNotes;
        touch();
    }

    public void replaceTags(List<String> tags) {
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public PromoterVenueProfileId getId()            { return id; }
    public PromoterId             getPromoterId()    { return promoterId; }
    public VenueId                getVenueId()       { return venueId; }
    public Instant                getCreatedAt()     { return createdAt; }
    public String                 getContactName()   { return contactName; }
    public String                 getContactPhone()  { return contactPhone; }
    public String                 getContactEmail()  { return contactEmail; }
    public String                 getInternalNotes() { return internalNotes; }
    public List<String>           getTags()          { return List.copyOf(tags); }
    public Instant                getUpdatedAt()     { return updatedAt; }
}
