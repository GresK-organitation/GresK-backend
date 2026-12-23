package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ItinerarySegmentRequest(
        @Schema(description = "El de un trayecto que ya estaba. Vacío si es nuevo") UUID id,
        @NotNull SegmentType type, @NotNull Instant departureAt, @NotBlank @Size(max = 255) String departureLocation, Instant arrivalAt,
        @NotBlank @Size(max = 255) String arrivalLocation, @Size(max = 255) String carrierOrOperator, @Size(max = 50) String segmentCode,
        @Size(max = 100) String confirmationReference, @Size(max = 255) String seatOrCapacityInfo, @Size(max = 500) String voucherUrl,
        @Size(max = 5000) String notes, @Size(max = 200) Set<@NotNull UUID> travelerIds) {

    public ItinerarySegment toSegment() {
        return new ItinerarySegment(id, type, departureAt, departureLocation, arrivalAt, arrivalLocation, carrierOrOperator, segmentCode,
                confirmationReference, seatOrCapacityInfo, voucherUrl, notes, travelerIds);
    }
}
