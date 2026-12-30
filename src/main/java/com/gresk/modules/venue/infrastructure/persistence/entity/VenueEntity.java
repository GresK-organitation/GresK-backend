package com.gresk.modules.venue.infrastructure.persistence.entity;

import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "venues")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class VenueEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "created_by_promoter_id")
    private UUID createdByPromoterId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "address_street",  nullable = false, length = 255) private String addressStreet;
    @Column(name = "address_city",    nullable = false, length = 100) private String addressCity;
    @Column(name = "address_country", nullable = false, length = 100) private String addressCountry;

    @Column(name = "latitude")  private Double latitude;
    @Column(name = "longitude") private Double longitude;

    @Column(name = "external_place_id", length = 255)
    private String externalPlaceId;

    @Column(name = "capacity_configurations", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String capacityConfigurationsJson;

    // Hora del reloj del recinto: sin este tipo, hibernate.jdbc.time_zone=UTC la desplazaría
    @JdbcTypeCode(SqlTypes.LOCAL_TIME)
    @Column(name = "curfew_hard_cutoff")             private LocalTime curfewHardCutoff;
    @Column(name = "curfew_max_decibels")            private Integer   curfewMaxDecibels;
    @Column(name = "curfew_restricted_days", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String curfewRestrictedDaysJson;
    @Column(name = "curfew_notes", columnDefinition = "TEXT") private String curfewNotes;

    @Column(name = "evac_document_asset_id", length = 512) private String    evacDocumentAssetId;
    @Column(name = "evac_certified_capacity")              private Integer   evacCertifiedCapacity;
    @Column(name = "evac_last_reviewed_at")                private LocalDate evacLastReviewedAt;
    @Column(name = "evac_reviewed_by", length = 255)       private String    evacReviewedBy;

    @Column(name = "licenses", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String licensesJson;

    @Column(name = "dock_access_height_m") private BigDecimal dockAccessHeightM;
    @Column(name = "dock_access_width_m")  private BigDecimal dockAccessWidthM;
    @Column(name = "dock_max_vehicle_kg")  private BigDecimal dockMaxVehicleKg;
    @JdbcTypeCode(SqlTypes.LOCAL_TIME)
    @Column(name = "dock_window_start")    private LocalTime  dockWindowStart;
    @JdbcTypeCode(SqlTypes.LOCAL_TIME)
    @Column(name = "dock_window_end")      private LocalTime  dockWindowEnd;
    @Column(name = "dock_count")           private Integer    dockCount;
    @Column(name = "dock_notes", columnDefinition = "TEXT") private String dockNotes;

    @Column(nullable = false) private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private VerificationStatus verificationStatus;

    @Column(name = "verified_at")                  private Instant verifiedAt;
    @Column(name = "verified_by", length = 255)    private String  verifiedBy;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false)                    private Instant updatedAt;

    @Version
    private Long version;

    /** Copia la ficha técnica y la verificación; el nombre, la dirección y quién la propuso no cambian. */
    public void updateSheet(VenueEntity changed) {
        capacityConfigurationsJson = changed.capacityConfigurationsJson;
        curfewHardCutoff           = changed.curfewHardCutoff;
        curfewMaxDecibels          = changed.curfewMaxDecibels;
        curfewRestrictedDaysJson   = changed.curfewRestrictedDaysJson;
        curfewNotes                = changed.curfewNotes;
        evacDocumentAssetId        = changed.evacDocumentAssetId;
        evacCertifiedCapacity      = changed.evacCertifiedCapacity;
        evacLastReviewedAt         = changed.evacLastReviewedAt;
        evacReviewedBy             = changed.evacReviewedBy;
        licensesJson               = changed.licensesJson;
        dockAccessHeightM          = changed.dockAccessHeightM;
        dockAccessWidthM           = changed.dockAccessWidthM;
        dockMaxVehicleKg           = changed.dockMaxVehicleKg;
        dockWindowStart            = changed.dockWindowStart;
        dockWindowEnd              = changed.dockWindowEnd;
        dockCount                  = changed.dockCount;
        dockNotes                  = changed.dockNotes;
        verificationStatus         = changed.verificationStatus;
        verifiedAt                 = changed.verifiedAt;
        verifiedBy                 = changed.verifiedBy;
        updatedAt                  = changed.updatedAt;
    }
}
