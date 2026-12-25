package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.TourStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** @param legs por su orden en la gira */
public record TourResponse(UUID id, UUID promoterId, UUID artistId, String name, LocalDate startDate, LocalDate endDate, TourStatus status,
                           List<Leg> legs, List<EmergencyContactResponse> emergencyContacts, List<PointOfInterestResponse> pointsOfInterest,
                           String notes, Instant createdAt, Instant updatedAt) {

    @Schema(name = "TourLegResponse")
    public record Leg(UUID bookingId, int sequenceOrder, LocalDate showDate, String venueName, String venueCity) {}
}
