package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.api.RiderItemCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChecklistResponse(
        UUID id,
        UUID eventId,
        UUID riderId,
        @Schema(description = "Solo cuenta lo obligatorio") int completionPercent,
        List<EntryResponse> items,
        @Schema(description = "Cuándo se avisó de que faltaban cosas; `null` si no se ha avisado") Instant alertSentAt,
        Instant createdAt,
        Instant updatedAt,
        @Schema(description = "Qué ha cambiado en el rider desde que se generó o se puso al día") ChangesResponse changes) {

    public record EntryResponse(UUID entryId, RiderItemCategory category, String description, int quantity, boolean required, boolean confirmed,
                                Instant confirmedAt, String confirmedNotes) {}

    /** Las descripciones de los ítems. */
    public record ChangesResponse(List<String> added, List<String> changed, List<String> removed) {}
}
