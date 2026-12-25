package com.gresk.modules.journal.infrastructure.web.dto;

import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.command.JournalEntrySheet;
import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.shared.domain.MusicGenre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateJournalEntryRequest(
        @Schema(description = "Obligatorio si no hay `artistId`", example = "Radiohead") @Size(max = 150) String artistName,
        @Schema(description = "Artista del catálogo") UUID artistId,
        @Schema(description = "No puede ser futura", example = "2019-07-12") @NotNull LocalDate date,
        @Schema(description = "Qué parte de la fecha se recuerda") @NotNull DatePrecision datePrecision,
        @Schema(example = "Sala Apolo") @Size(max = 150) String venueName,
        @Schema(example = "Barcelona") @Size(max = 100) String city,
        @Schema(description = "Evento del catálogo") UUID eventId,
        @Size(max = 1000) String notes,
        @Size(max = 10) List<@Valid @NotNull RatingCriterionRequest> criteria,
        MusicGenre genre,
        @Schema(description = "`PRIVATE` si no se indica") JournalVisibility visibility
) {
    public CreateJournalEntryCommand toCommand(UUID userId, JournalEntrySource source) {
        return new CreateJournalEntryCommand(userId, source, new JournalEntrySheet(artistName, artistId, date, datePrecision, venueName, city,
                eventId, notes, RatingCriteria.toInputs(criteria), genre, visibility == null ? JournalVisibility.PRIVATE : visibility));
    }
}
