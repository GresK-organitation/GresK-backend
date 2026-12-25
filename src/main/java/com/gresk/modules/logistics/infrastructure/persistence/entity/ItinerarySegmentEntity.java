package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "itinerary_segments")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ItinerarySegmentEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id", updatable = false, nullable = false)
    private ItineraryEntity itinerary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SegmentType type;

    @Column(name = "departure_at", nullable = false) private Instant departureAt;
    @Column(name = "departure_location", nullable = false) private String departureLocation;
    @Column(name = "arrival_at") private Instant arrivalAt;
    @Column(name = "arrival_location", nullable = false) private String arrivalLocation;
    @Column(name = "carrier_or_operator") private String carrierOrOperator;
    @Column(name = "segment_code", length = 50) private String segmentCode;
    @Column(name = "confirmation_reference", length = 100) private String confirmationReference;
    @Column(name = "seat_or_capacity_info") private String seatOrCapacityInfo;
    @Column(name = "voucher_url", length = 500) private String voucherUrl;
    @Column(columnDefinition = "TEXT") private String notes;

    @ElementCollection
    @CollectionTable(name = "itinerary_segment_travelers", joinColumns = @JoinColumn(name = "segment_id"))
    @Column(name = "traveler_id", nullable = false)
    @BatchSize(size = 100)
    @Builder.Default
    private Set<UUID> travelerIds = new HashSet<>();

    void update(ItinerarySegmentEntity changed) {
        type = changed.type;
        departureAt = changed.departureAt;
        departureLocation = changed.departureLocation;
        arrivalAt = changed.arrivalAt;
        arrivalLocation = changed.arrivalLocation;
        carrierOrOperator = changed.carrierOrOperator;
        segmentCode = changed.segmentCode;
        confirmationReference = changed.confirmationReference;
        seatOrCapacityInfo = changed.seatOrCapacityInfo;
        voucherUrl = changed.voucherUrl;
        notes = changed.notes;
        ChildRows.replaceValues(travelerIds, changed.travelerIds);
    }

    ItinerarySegmentEntity in(ItineraryEntity parent) {
        itinerary = parent;
        return this;
    }
}
