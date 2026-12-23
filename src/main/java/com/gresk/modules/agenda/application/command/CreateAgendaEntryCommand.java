package com.gresk.modules.agenda.application.command;

import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;

import java.util.UUID;

/** @param recurrence {@code null} si no se repite */
public record CreateAgendaEntryCommand(UUID promoterId, EntryType type, EntryDetails details, RecurrenceRule recurrence) {}
