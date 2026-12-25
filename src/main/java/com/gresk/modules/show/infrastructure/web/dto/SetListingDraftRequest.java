package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Schema(example = """
        {"genres": ["INDIE"], "ticketPrice": 20, "currency": "EUR", "totalCapacity": 300,
         "description": "Presentan disco", "artistIds": ["3fa85f64-5717-4562-b3fc-2c963f66afa6"]}""")
public record SetListingDraftRequest(
        @NotEmpty Set<@NotNull MusicGenre> genres,
        @Schema(example = "20") @NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") BigDecimal ticketPrice,
        @Schema(example = "EUR") @NotNull @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency,
        @Schema(description = "Entradas a la venta: como mucho, el aforo elegido", example = "300") @NotNull @Min(1) Integer totalCapacity,
        String description,
        @Schema(description = "En el orden del cartel, cabeza primero") List<@NotNull UUID> artistIds) {

    public SetListingDraftCommand toCommand(UUID showId, UUID promoterId, FileUpload coverImage) {
        return new SetListingDraftCommand(showId, promoterId, genres, ticketPrice, currency, totalCapacity, description, coverImage, artistIds);
    }
}
