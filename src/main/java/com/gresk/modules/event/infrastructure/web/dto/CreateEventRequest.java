package com.gresk.modules.event.infrastructure.web.dto;

import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.command.EventSheet;
import com.gresk.shared.domain.FileUpload;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Datos del evento nuevo. La rebaja es opcional: solo cuenta si {@code flashDealEnabled} es {@code true}. */
public record CreateEventRequest(
        @NotBlank @Size(max = 255) @Schema(example = "Mourn en Sidecar") String title,
        @Size(max = 5000) String description,
        @NotEmpty @Schema(example = "[\"INDIE\", \"PUNK\"]") List<@NotBlank String> genres,
        @NotNull @DecimalMin("0.01") @DecimalMax("99999.99") @Schema(example = "18.00") BigDecimal price,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "Código de moneda de tres letras") @Schema(example = "EUR") String currency,
        @NotNull @Min(1) @Schema(example = "300") Integer totalCapacity,
        @NotNull @Schema(example = "2027-03-12T20:30:00Z") Instant eventDate,
        Instant revealAt,
        @NotNull UUID venueId,
        @Schema(description = "En el orden del cartel, cabeza primero") List<@NotNull UUID> artistIds,
        Boolean flashDealEnabled,
        @Min(1) Integer flashDealHoursThreshold,
        @Min(1) @Max(99) Integer flashDealDiscountPercent) {

    public CreateEventCommand toCommand(UUID promoterId, FileUpload coverImage) {
        EventSheet sheet = new EventSheet(title, description, genres, price, currency, totalCapacity, eventDate, venueId,
                artistIds, coverImage);
        return new CreateEventCommand(promoterId, sheet, revealAt, Boolean.TRUE.equals(flashDealEnabled)
                ? new CreateEventCommand.FlashDealCommand(flashDealHoursThreshold, flashDealDiscountPercent) : null);
    }
}
