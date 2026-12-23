package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalEvent;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.domain.port.out.CalendarEventMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Lleva a la agenda lo que ha cambiado en el calendario externo. Aplicar dos veces lo mismo no cambia nada. */
@Component
@RequiredArgsConstructor
class ExternalChangesApplier {

    private static final int BATCH = 200;
    private static final int MAX_TITLE = 255;
    private static final String UNTITLED = "(Sin título)";

    private final AgendaEntryRepository entries;
    private final CalendarEventMappingRepository mappings;
    private final TransactionOperations transaction;

    /** Cuántos eventos han cambiado algo en la agenda, sin contar los borrados. */
    int apply(CalendarSyncAccount account, ExternalChanges changes) {
        int applied = 0;
        for (List<ExternalEvent> batch : batches(changes.changed())) {
            applied += transaction.execute(status -> applyChanged(account, batch));
        }
        for (List<String> batch : batches(changes.deletedIds())) {
            transaction.executeWithoutResult(status -> mappings.findByExternalIds(account.getId(), batch).forEach(this::delete));
        }
        return applied;
    }

    private int applyChanged(CalendarSyncAccount account, List<ExternalEvent> events) {
        Map<String, CalendarEventMapping> known = mappings.findByExternalIds(account.getId(), events.stream().map(ExternalEvent::id).toList())
                .stream().collect(Collectors.toMap(CalendarEventMapping::externalEventId, Function.identity(), (first, other) -> first));
        Map<AgendaEntryId, AgendaEntry> local = entries.findAll(known.values().stream().map(CalendarEventMapping::entryId).toList()).stream()
                .collect(Collectors.toMap(AgendaEntry::getId, Function.identity()));
        int applied = 0;
        for (ExternalEvent event : events) {
            CalendarEventMapping mapping = known.get(event.id());
            // Sin fecha no cabe en la agenda; con la misma versión, es el eco de lo que ya tenemos
            if (event.startAt() == null || mapping != null && mapping.isSameVersion(event)) continue;
            if (mapping == null) {
                create(account, event);
                applied++;
            } else if (local.containsKey(mapping.entryId())) {
                update(local.get(mapping.entryId()), mapping, event);
                applied++;
            }
        }
        return applied;
    }

    private void create(CalendarSyncAccount account, ExternalEvent event) {
        AgendaEntry created = entries.save(AgendaEntry.create(account.getPromoterId(), EntryType.APPOINTMENT,
                EntryDetails.of(title(event), event.startAt(), event.endAt(), event.allDay()), null));
        mappings.save(new CalendarEventMapping(account.getId(), created.getId(), event.id(), event.version(), null, Instant.now()));
    }

    /** El calendario externo solo manda en el título y el horario. */
    private void update(AgendaEntry entry, CalendarEventMapping mapping, ExternalEvent event) {
        entry.edit(entry.getDetails().with(title(event), event.startAt(), event.endAt()));
        entries.save(entry);
        mappings.save(mapping.pulled(event.version(), Instant.now()));
    }

    private void delete(CalendarEventMapping mapping) {
        mappings.delete(mapping);
        entries.delete(mapping.entryId());
    }

    private static String title(ExternalEvent event) {
        if (event.title() == null || event.title().isBlank()) return UNTITLED;
        return event.title().length() <= MAX_TITLE ? event.title() : event.title().substring(0, MAX_TITLE);
    }

    private static <T> List<List<T>> batches(List<T> all) {
        return IntStream.iterate(0, from -> from < all.size(), from -> from + BATCH)
                .mapToObj(from -> all.subList(from, Math.min(from + BATCH, all.size()))).toList();
    }
}
