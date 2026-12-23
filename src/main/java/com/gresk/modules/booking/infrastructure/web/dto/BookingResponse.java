package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID promoterId,
        UUID artistId,
        @Schema(description = "`null` si el artista ya no existe") String artistName,
        @Schema(description = "`null` si el recinto no está en el catálogo") UUID venueId,
        String venueName,
        String venueCountry,
        String venueRegion,
        String venueCity,
        Double venueRadiusKm,
        Instant eventDate,
        BookingStatus status,
        @Schema(description = "`null` si está confirmada") Instant holdExpiresAt,
        @Schema(description = "Por fecha") List<MilestoneResponse> milestones,
        @Schema(description = "`null` si no la tiene") DaySheetResponse daySheet,
        String exclusivityCountry,
        String exclusivityRegion,
        String exclusivityCity,
        Double exclusivityRadiusKm,
        Integer exclusivityDaysBefore,
        Integer exclusivityDaysAfter,
        UUID linkedEventId,
        UUID linkedContractId,
        String notes,
        Instant createdAt,
        Instant updatedAt) {

    public record MilestoneResponse(UUID milestoneId, MilestoneType type, String title, int offsetDays, Instant dueDate,
                                    MilestoneStatus status, Instant completedAt, String notes) {}
}
