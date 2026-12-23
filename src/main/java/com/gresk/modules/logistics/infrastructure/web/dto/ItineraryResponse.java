package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** @param segments por hora de salida */
public record ItineraryResponse(UUID id, UUID tourId, List<Segment> segments, Instant updatedAt) {

    @Schema(name = "ItinerarySegmentResponse")
    public record Segment(UUID id, SegmentType type, Instant departureAt, String departureLocation, Instant arrivalAt, String arrivalLocation,
                          String carrierOrOperator, String segmentCode, String confirmationReference, String seatOrCapacityInfo,
                          String voucherUrl, String notes, Set<UUID> travelerIds) {}
}
