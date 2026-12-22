package com.gresk.modules.event.application.query;

import java.time.Instant;
import java.util.UUID;

/** @param to excluida */
public record CalendarEventsQuery(UUID promoterId, Instant from, Instant to) {}
