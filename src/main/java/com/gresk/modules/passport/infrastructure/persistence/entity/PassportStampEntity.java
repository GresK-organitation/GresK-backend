package com.gresk.modules.passport.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "passport_stamps")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassportStampEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "ticket_id", nullable = false, unique = true)
    private UUID ticketId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "venue_id")
    private UUID venueId;

    @Column(name = "venue_capacity_snapshot", nullable = false)
    private int venueCapacitySnapshot;

    @Column(name = "poster_asset_id", length = 512)
    private String posterAssetId;

    @Column(name = "event_title", length = 255)
    private String eventTitle;

    @Column(name = "venue_name", length = 255)
    private String venueName;

    @Column(name = "venue_city", length = 100)
    private String venueCity;

    @Column(name = "event_date")
    private Instant eventDate;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "revocation_code", length = 50)
    private String revocationCode;

    @Column(name = "revocation_detail", length = 500)
    private String revocationDetail;
}
