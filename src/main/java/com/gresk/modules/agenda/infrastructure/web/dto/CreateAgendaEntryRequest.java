package com.gresk.modules.agenda.infrastructure.web.dto;

import com.gresk.modules.agenda.application.command.CreateAgendaEntryCommand;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Schema(example = """
        {"type": "APPOINTMENT", "title": "Reunión con la sala", "startAt": "2027-02-01T09:00:00Z", "endAt": "2027-02-01T10:00:00Z",
         "allDay": false, "recurrenceFrequency": "WEEKLY", "recurrenceInterval": 1, "recurrenceCount": 4, "reminderMinutesBefore": 60}""")
public record CreateAgendaEntryRequest(
        @NotNull EntryType type,
        @NotBlank @Size(max = 255) String title,
        @Size(max = 5000) String description,
        @Schema(description = "Obligatorio en citas y recordatorios, y en todo lo que se repite") Instant startAt,
        Instant endAt,
        boolean allDay,
        @Schema(example = "#FF3B00") @Pattern(regexp = "#[0-9A-Fa-f]{6}") String color,
        @Size(max = 100) String label,
        LinkedEntityType linkedEntityType,
        @Schema(description = "Va junto con `linkedEntityType`") UUID linkedEntityId,
        @Schema(description = "Sin ella, la entrada no se repite") RecurrenceFrequency recurrenceFrequency,
        @Schema(description = "Cada cuántos días, semanas o meses; por defecto 1") @Min(1) @Max(1000) Integer recurrenceInterval,
        @Schema(description = "Cuántas veces en total") @Min(1) @Max(10_000) Integer recurrenceCount,
        Instant recurrenceUntil,
        @Schema(description = "Días de la semana, para `WEEKLY`") Set<@NotNull DayOfWeek> recurrenceByDay,
        @Schema(description = "Día del mes, para `MONTHLY`") @Min(1) @Max(31) Integer recurrenceByMonthDay,
        @Schema(description = "Minutos antes de empezar en que se avisa por email") @Min(0) @Max(525_600) Integer reminderMinutesBefore) {

    public CreateAgendaEntryCommand toCommand(UUID promoterId) {
        EntryDetails details = new AgendaEntryRequest(title, description, startAt, endAt, allDay, color, label, linkedEntityType, linkedEntityId,
                reminderMinutesBefore).toDetails();
        RecurrenceRule recurrence = recurrenceFrequency == null ? null : new RecurrenceRule(recurrenceFrequency,
                recurrenceInterval == null ? 1 : recurrenceInterval, recurrenceCount, recurrenceUntil, recurrenceByDay, recurrenceByMonthDay);
        return new CreateAgendaEntryCommand(promoterId, type, details, recurrence);
    }
}
