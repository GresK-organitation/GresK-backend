package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.dto.AgendaItem;
import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.application.port.in.GetAgendaViewUseCase;
import com.gresk.modules.agenda.application.query.AgendaViewQuery;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.event.api.EventApi;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAgendaViewService implements GetAgendaViewUseCase {

    private final AgendaEntryRepository entries;
    private final EventApi events;

    @Override
    public List<AgendaItem> execute(AgendaViewQuery query) {
        List<AgendaItem> items = new ArrayList<>();
        Set<EntryType> types = Arrays.stream(EntryType.values()).filter(type -> query.types().contains(AgendaItemType.valueOf(type.name())))
                .collect(Collectors.toSet());
        if (!types.isEmpty()) {
            PromoterId promoter = PromoterId.of(query.promoterId());
            entries.findSingle(promoter, query.period()).stream().filter(entry -> types.contains(entry.getType()))
                    .map(AgendaItem.Entry::single).forEach(items::add);
            addOccurrences(entries.findSeries(promoter, query.period()).stream().filter(entry -> types.contains(entry.getType())).toList(),
                    query.period(), items);
        }
        if (query.types().contains(AgendaItemType.GRESK_EVENT)) {
            events.findByPromoter(query.promoterId(), query.period().from(), query.period().to()).stream()
                    .map(AgendaItem.Concert::new).forEach(items::add);
        }
        items.sort(Comparator.comparing(AgendaItem::startAt, Comparator.nullsLast(Comparator.naturalOrder())));
        return items;
    }

    /** Las repeticiones que alguien ha cambiado ya salen por su cuenta, y las borradas no salen. */
    private void addOccurrences(List<AgendaEntry> series, AgendaPeriod period, List<AgendaItem> items) {
        Map<AgendaEntryId, List<Instant>> replaced = entries.findReplacedOccurrences(series.stream().map(AgendaEntry::getId).toList());
        for (AgendaEntry entry : series) {
            Set<LocalDate> skipped = replaced.getOrDefault(entry.getId(), List.of()).stream().map(RecurrenceRule::dayOf).collect(Collectors.toSet());
            entry.occurrences(period).stream().filter(occurrence -> !skipped.contains(RecurrenceRule.dayOf(occurrence)))
                    .map(occurrence -> AgendaItem.Entry.occurrence(entry, occurrence)).forEach(items::add);
        }
    }
}
