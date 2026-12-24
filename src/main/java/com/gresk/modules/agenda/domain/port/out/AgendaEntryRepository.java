package com.gresk.modules.agenda.domain.port.out;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface AgendaEntryRepository {

    AgendaEntry save(AgendaEntry entry);

    Optional<AgendaEntry> findById(AgendaEntryId id);

    Optional<AgendaEntry> findByIdAndPromoter(AgendaEntryId id, PromoterId promoterId);

    List<AgendaEntry> findAll(Collection<AgendaEntryId> ids);

    /** Las que se pintan tal cual: las que no se repiten y las que sustituyen a una repetición. No incluye las borradas. */
    List<AgendaEntry> findSingle(PromoterId promoterId, AgendaPeriod period);

    /** Las series que pueden tener alguna repetición en el periodo. */
    List<AgendaEntry> findSeries(PromoterId promoterId, AgendaPeriod period);

    /** Qué repeticiones de esas series se han cambiado o borrado. */
    Map<AgendaEntryId, List<Instant>> findReplacedOccurrences(Collection<AgendaEntryId> seriesIds);

    /** Las que no se repiten y todavía no están en ese calendario externo, por fecha y como mucho {@code limit}. */
    List<AgendaEntry> findNotIn(CalendarSyncAccountId accountId, PromoterId promoterId, AgendaPeriod period, int limit);

    /** Las que hay que recordar ya: ni avisadas, ni completadas, ni borradas. Deja fuera las que empezaron antes de {@code startedAfter}. */
    List<AgendaEntry> findDueReminders(Instant now, Instant startedAfter, int limit);

    /** Si es una serie, se lleva sus excepciones. */
    void delete(AgendaEntryId id);

    /** Deja como estaban las repeticiones cambiadas o borradas de una serie en {@code [from, to)}. */
    void deleteReplacedOccurrences(AgendaEntryId seriesId, Instant from, Instant to);

    default void deleteReplacedOccurrences(AgendaEntryId seriesId, Instant from) {
        deleteReplacedOccurrences(seriesId, from, Instant.parse("9999-12-31T00:00:00Z"));
    }

    /** Las tareas sin completar vinculadas a un evento, por fecha y las que no tienen al final. */
    List<AgendaEntry> findOpenTasks(UUID eventId, PromoterId promoterId, int limit);
}
