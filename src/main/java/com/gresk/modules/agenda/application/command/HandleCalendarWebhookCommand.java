package com.gresk.modules.agenda.application.command;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;

/** @param secret el que dimos al proveedor al abrir el canal */
public record HandleCalendarWebhookCommand(CalendarProvider provider, String channelId, String secret) {}
