package com.gresk.modules.agenda.application.command;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;

public record CompleteCalendarConnectionCommand(CalendarProvider provider, String state, String code) {}
