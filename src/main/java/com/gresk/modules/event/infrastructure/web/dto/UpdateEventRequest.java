package com.gresk.modules.event.infrastructure.web.dto;

import com.gresk.modules.event.application.command.EventSheet;
import com.gresk.modules.event.application.command.UpdateEventCommand;
import com.gresk.shared.domain.FileUpload;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Solo se cambian los campos que se envían; una lista vacía vacía la que hubiera. */
public record UpdateEventRequest(
        @Size(max = 255) String title,
        @Size(max = 5000) String description,
        List<@NotBlank String> genres,
        @DecimalMin("0.01") @DecimalMax("99999.99") BigDecimal price,
        @Pattern(regexp = "[A-Z]{3}", message = "Código de moneda de tres letras") String currency,
        @Min(1) Integer totalCapacity,
        Instant eventDate,
        UUID venueId,
        List<@NotNull UUID> artistIds) {

    public UpdateEventCommand toCommand(UUID eventId, UUID promoterId, FileUpload coverImage) {
        return new UpdateEventCommand(eventId, promoterId, new EventSheet(title, description, genres, price, currency, totalCapacity,
                eventDate, venueId, artistIds, coverImage));
    }
}
