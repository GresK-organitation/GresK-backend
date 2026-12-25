package com.gresk.modules.passport.infrastructure.persistence.entity;

import com.gresk.modules.passport.domain.model.RevocationReason;
import com.gresk.modules.passport.domain.model.StampStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "passport_stamps")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PassportStampEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "ticket_id", nullable = false, updatable = false)
    private UUID ticketId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "venue_id", updatable = false)
    private UUID venueId;

    @Column(name = "venue_capacity_snapshot", nullable = false, updatable = false)
    private int venueCapacity;

    @Column(name = "poster_asset_id", length = 512, updatable = false)
    private String posterAssetId;

    @Column(name = "event_title", updatable = false)
    private String eventTitle;

    @Column(name = "venue_name", updatable = false)
    private String venueName;

    @Column(name = "venue_city", length = 100, updatable = false)
    private String venueCity;

    @Column(name = "event_date", updatable = false)
    private Instant eventDate;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StampStatus status;

    @Column(name = "revocation_code", length = 50)
    private String revocationCode;

    @Column(name = "revocation_detail", length = 500)
    private String revocationDetail;

    @Version
    private Long version;

    /** Un sello solo cambia al retirarlo. */
    public void update(StampStatus newStatus, RevocationReason reason) {
        status = newStatus;
        revocationCode = reason == null ? null : reason.code();
        revocationDetail = reason == null ? null : reason.detail();
    }
}
