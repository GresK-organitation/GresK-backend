package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;

import java.util.List;
import java.util.UUID;

/**
 * Fotos y vídeos de un concierto: los míos y los de la gente a la que sigo. No salen los de desconocidos, porque al subirlos la app
 * promete que solo los ven los seguidores.
 */
public interface ListEventJournalUseCase {

    List<AuthoredJournalEntry> execute(UUID eventId, UUID viewerId);
}
