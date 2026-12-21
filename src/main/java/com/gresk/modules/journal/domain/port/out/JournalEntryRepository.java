package com.gresk.modules.journal.domain.port.out;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.user.domain.model.UserId;
import java.time.Instant;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryId;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface JournalEntryRepository {
    JournalEntry save(JournalEntry entry);
    Optional<JournalEntry> findById(JournalEntryId id);
    List<JournalEntry> findAll(JournalEntryFilter filter, PageRequest pageRequest);
    long count(JournalEntryFilter filter);
    /**
     * Entradas públicas, escritas a mano y con fotos o vídeos, publicadas desde {@code since} por
     * {@code authors}. Excluye las que {@code viewer} ha reportado y las retiradas. De nueva a antigua.
     */
    List<JournalEntry> findRecentPublicWithMedia(List<UserId> authors, Instant since, UserId viewer, int limit);
    /**
     * Entradas con fotos o vídeos de un concierto: las de {@code viewer} y las públicas, escritas a mano,
     * de {@code authors}. Excluye las que {@code viewer} ha reportado y las retiradas. De nueva a antigua.
     */
    List<JournalEntry> findEventMedia(EventId eventId, List<UserId> authors, UserId viewer, int limit);

    void deleteById(JournalEntryId id);
}
