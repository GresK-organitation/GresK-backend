package com.gresk.modules.journal.api.event;

import java.util.UUID;

/** Alguien ha añadido una entrada a su diario. */
public record JournalEntryCreatedEvent(UUID userId) {}
