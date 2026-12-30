package com.gresk.modules.journal.application.port.in;

import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;

import java.util.List;
import java.util.UUID;

/** Fotos y vídeos de la gente a la que sigo, de los últimos 30 días: las historias de Inicio. */
public interface ListFollowingJournalUseCase {

    List<AuthoredJournalEntry> execute(UUID viewerId);
}
