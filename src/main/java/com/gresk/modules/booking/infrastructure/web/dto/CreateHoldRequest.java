package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.application.command.CreateHoldCommand;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CreateHoldRequest(
        @NotNull UUID artistId,
        @NotNull @Valid VenueRefRequest venue,
        @NotNull Instant eventDate,
        @Schema(description = "`HOLD_1` o `HOLD_2`") @NotNull BookingStatus holdLevel,
        @NotNull Instant holdExpiresAt,
        @Size(max = 50) List<@NotNull @Valid MilestoneBlueprintRequest> milestoneBlueprints,
        @Valid ExclusivityRequest exclusivity,
        @Size(max = 5000) String notes,
        @Schema(description = "Reservar aunque choque con la exclusividad de otra fecha del artista") boolean forceIgnoreConflicts) {

    public record MilestoneBlueprintRequest(
            @NotNull MilestoneType type,
            @NotBlank @Size(max = 255) String title,
            @Schema(description = "Días respecto al concierto; negativo es antes", example = "-30") @Min(-3650) @Max(3650) int offsetDays) {}

    @Schema(description = "El artista no toca en esa zona desde `daysBefore` días antes hasta `daysAfter` después")
    public record ExclusivityRequest(
            @NotBlank @Size(max = 100) String country,
            @Size(max = 100) String region,
            @NotBlank @Size(max = 100) String city,
            @Positive Double radiusKm,
            @PositiveOrZero @Max(3650) int daysBefore,
            @PositiveOrZero @Max(3650) int daysAfter) {}

    public CreateHoldCommand toCommand(UUID promoterId) {
        List<MilestoneBlueprint> milestones = milestoneBlueprints == null ? List.of() : milestoneBlueprints.stream()
                .map(milestone -> new MilestoneBlueprint(milestone.type(), milestone.title(), milestone.offsetDays())).toList();
        TerritorialExclusivity territorial = exclusivity == null ? null : new TerritorialExclusivity(
                new Territory(exclusivity.country(), exclusivity.region(), exclusivity.city(), exclusivity.radiusKm()),
                exclusivity.daysBefore(), exclusivity.daysAfter());
        return new CreateHoldCommand(promoterId, artistId, venue.toVenue(), eventDate, holdLevel, holdExpiresAt, milestones, territorial,
                notes, forceIgnoreConflicts);
    }
}
