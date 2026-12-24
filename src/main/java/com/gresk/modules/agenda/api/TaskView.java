package com.gresk.modules.agenda.api;

import java.time.Instant;
import java.util.UUID;

/** @param at {@code null} si no tiene fecha */
public record TaskView(UUID id, String title, Instant at) {}
