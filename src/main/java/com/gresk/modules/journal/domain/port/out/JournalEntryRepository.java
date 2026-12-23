package com.gresk.modules.journal.domain.port.out;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JournalEntryRepository {

    JournalEntry save(JournalEntry entry);

    Optional<JournalEntry> findById(JournalEntryId id);

    List<JournalEntry> findAllById(Collection<JournalEntryId> ids);

    /** Por la fecha del concierto, el más reciente primero. */
    PageResult<JournalEntry> find(JournalEntryFilter filter, PageQuery page);

    /**
     * Entradas públicas, escritas a mano y con fotos o vídeos, que esos autores han publicado desde {@code since}. Sin las que
     * {@code viewer} ha reportado ni las retiradas. La última escrita primero.
     */
    List<JournalEntry> findRecentPublicWithMedia(Collection<UserId> authors, Instant since, UserId viewer, int limit);

    /**
     * Entradas con fotos o vídeos de un concierto: las de {@code viewer} y las públicas, escritas a mano, de esos autores. Sin las
     * que {@code viewer} ha reportado ni las retiradas. La última escrita primero.
     */
    List<JournalEntry> findEventMedia(EventId eventId, Collection<UserId> authors, UserId viewer, int limit);

    void delete(JournalEntryId id);
}
