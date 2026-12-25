package com.gresk.modules.journal.infrastructure.web.dto;

import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.shared.domain.MusicGenre;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record JournalEntryResponse(
        UUID entryId,
        UUID userId,
        @Schema(example = "Radiohead") String artistName,
        UUID artistId,
        LocalDate date,
        DatePrecision datePrecision,
        @Schema(example = "Sala Apolo") String venueName,
        @Schema(example = "Barcelona") String city,
        UUID eventId,
        String notes,
        List<Criterion> criteria,
        List<Media> media,
        MusicGenre genre,
        JournalVisibility visibility,
        JournalEntrySource source,
        Instant createdAt,
        Instant updatedAt
) {
    public record Criterion(@Schema(example = "Luces") String label, @Schema(example = "5") int value) {}

    public record Media(UUID mediaId, JournalMediaType mediaType, String url, int displayOrder,
                        @Schema(description = "Solo en los vídeos") Integer durationSeconds) {}
}
