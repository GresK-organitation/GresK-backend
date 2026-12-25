package com.gresk.modules.venue.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "promoter_venue_profiles")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PromoterVenueProfileEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false)
    private UUID promoterId;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @Column(name = "contact_name",  length = 255) private String contactName;
    @Column(name = "contact_phone", length = 50)  private String contactPhone;
    @Column(name = "contact_email", length = 255) private String contactEmail;

    @Column(name = "internal_notes", columnDefinition = "TEXT") private String internalNotes;

    @Column(name = "tags", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String tagsJson;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false)                    private Instant updatedAt;

    @Version
    private Long version;

    public void updateNotes(PromoterVenueProfileEntity changed) {
        contactName   = changed.contactName;
        contactPhone  = changed.contactPhone;
        contactEmail  = changed.contactEmail;
        internalNotes = changed.internalNotes;
        tagsJson      = changed.tagsJson;
        updatedAt     = changed.updatedAt;
    }
}
