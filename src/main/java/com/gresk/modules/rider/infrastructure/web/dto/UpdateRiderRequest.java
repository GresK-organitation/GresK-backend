package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.application.command.UpdateRiderCommand;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StageElementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateRiderRequest(
        @Schema(description = "Sin él, se conserva") @Size(max = 255) String name,
        @Schema(example = "45") @PositiveOrZero Integer soundCheckDurationMinutes,
        @Size(max = 5000) String soundCheckNotes,
        @Schema(description = "Sin él, se conserva") @Size(max = 100) List<@NotNull @Valid StaffRequest> staff,
        @Schema(description = "Sin ellas, se conservan") @Valid StageDimensionsRequest stageDimensions,
        @Schema(description = "Plano del escenario. Sin él, se conserva") @Size(max = 200) List<@NotNull @Valid StageElementRequest> stageElements,
        @Size(max = 10000) String additionalNotes,
        @Size(max = 10000) String hospitalityNotes) {

    public record StaffRequest(
            @Schema(example = "Batería") @NotBlank @Size(max = 100) String role,
            @Schema(example = "Ana") @NotBlank @Size(max = 100) String name) {}

    public record StageDimensionsRequest(
            @Schema(example = "8") @PositiveOrZero @DecimalMax("9999.99") BigDecimal widthMeters,
            @Schema(example = "6") @PositiveOrZero @DecimalMax("9999.99") BigDecimal depthMeters,
            @Schema(example = "3") @PositiveOrZero @DecimalMax("9999.99") BigDecimal minHeightMeters,
            @Schema(example = "6") @PositiveOrZero Integer powerOutlets,
            Boolean hasDrumRiser) {}

    public record StageElementRequest(
            @Schema(description = "Sin él, es un elemento nuevo") UUID elementId,
            @NotNull StageElementType type,
            @Schema(description = "Desde la izquierda", example = "50") @NotNull @DecimalMin("0") @DecimalMax("100") Double xPercent,
            @Schema(description = "Desde el público", example = "20") @NotNull @DecimalMin("0") @DecimalMax("100") Double yPercent,
            Integer rotationDegrees,
            @Size(max = 100) String label) {}

    public UpdateRiderCommand toCommand(UUID riderId, UUID promoterId) {
        return new UpdateRiderCommand(riderId, promoterId, name, new SoundCheck(soundCheckDurationMinutes, soundCheckNotes),
                staff == null ? null : staff.stream().map(person -> new StaffMember(person.role(), person.name())).toList(),
                stageDimensions == null ? null : new StageDimensions(stageDimensions.widthMeters(), stageDimensions.depthMeters(),
                        stageDimensions.minHeightMeters(), stageDimensions.powerOutlets(), Boolean.TRUE.equals(stageDimensions.hasDrumRiser())),
                stageElements == null ? null : stageElements.stream().map(element -> new StageElement(element.elementId(), element.type(),
                        element.xPercent(), element.yPercent(), element.rotationDegrees(), element.label())).toList(),
                additionalNotes, hospitalityNotes);
    }
}
