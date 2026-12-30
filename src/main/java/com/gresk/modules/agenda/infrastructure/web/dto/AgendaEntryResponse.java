package com.gresk.modules.agenda.infrastructure.web.dto;

import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record AgendaEntryResponse(
        UUID id,
        UUID promoterId,
        EntryType type,
        String title,
        String description,
        Instant startAt,
        Instant endAt,
        boolean allDay,
        boolean completed,
        boolean cancelled,
        String color,
        String label,
        LinkedEntityType linkedEntityType,
        UUID linkedEntityId,
        RecurrenceFrequency recurrenceFrequency,
        Integer recurrenceInterval,
        Integer recurrenceCount,
        Instant recurrenceUntil,
        @Schema(description = "Días separados por comas", example = "MONDAY,THURSDAY") String recurrenceByDay,
        Integer recurrenceByMonthDay,
        @Schema(description = "Si sustituye a una repetición, la serie a la que pertenece") UUID seriesId,
        @Schema(description = "Y la repetición a la que sustituye") Instant exceptionDate,
        Integer reminderMinutesBefore,
        Instant createdAt) {}
