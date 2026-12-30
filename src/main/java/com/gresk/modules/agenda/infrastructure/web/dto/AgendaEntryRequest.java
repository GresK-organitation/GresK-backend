package com.gresk.modules.agenda.infrastructure.web.dto;

import com.gresk.modules.agenda.domain.model.valueobject.EntityReference;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/** Lo que se puede editar de una entrada. Al editar sustituye a todo lo que había. */
public record AgendaEntryRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 5000) String description,
        @Schema(description = "Obligatorio en citas y recordatorios, y en todo lo que se repite") Instant startAt,
        Instant endAt,
        boolean allDay,
        @Schema(example = "#FF3B00") @Pattern(regexp = "#[0-9A-Fa-f]{6}") String color,
        @Size(max = 100) String label,
        LinkedEntityType linkedEntityType,
        @Schema(description = "Va junto con `linkedEntityType`") UUID linkedEntityId,
        @Schema(description = "Minutos antes de empezar en que se avisa por email") @Min(0) @Max(525_600) Integer reminderMinutesBefore) {

    public EntryDetails toDetails() {
        EntityReference linked = linkedEntityType == null || linkedEntityId == null ? null : new EntityReference(linkedEntityType, linkedEntityId);
        return new EntryDetails(title, description, startAt, endAt, allDay, color, label, linked, reminderMinutesBefore);
    }
}
