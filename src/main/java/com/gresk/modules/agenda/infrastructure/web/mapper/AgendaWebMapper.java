package com.gresk.modules.agenda.infrastructure.web.mapper;

import com.gresk.modules.agenda.application.dto.AgendaItem;
import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.EntityReference;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.infrastructure.web.dto.AgendaEntryResponse;
import com.gresk.modules.agenda.infrastructure.web.dto.AgendaViewResponse;
import com.gresk.modules.event.api.EventView;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AgendaWebMapper {

    public AgendaEntryResponse toResponse(AgendaEntry entry) {
        EntryDetails details = entry.getDetails();
        EntityReference linked = details.linkedEntity();
        RecurrenceRule rule = entry.getRecurrenceRule();
        return new AgendaEntryResponse(entry.getId().value(), entry.getPromoterId().value(), entry.getType(), details.title(),
                details.description(), details.startAt(), details.endAt(), details.allDay(), entry.isCompleted(), entry.isCancelled(),
                details.color(), details.label(), linked == null ? null : linked.type(), linked == null ? null : linked.entityId(),
                rule == null ? null : rule.frequency(), rule == null ? null : rule.interval(), rule == null ? null : rule.count(),
                rule == null ? null : rule.until(), rule == null ? null : toText(rule.byDay()), rule == null ? null : rule.byMonthDay(),
                entry.getSeriesId() == null ? null : entry.getSeriesId().value(), entry.getExceptionDate(),
                details.reminderMinutesBefore(), entry.getCreatedAt());
    }

    public AgendaViewResponse toResponse(List<AgendaItem> items) {
        return new AgendaViewResponse(items.stream().map(item -> switch (item) {
            case AgendaItem.Entry entry -> toItem(entry);
            case AgendaItem.Concert concert -> toItem(concert.event());
        }).toList());
    }

    private static AgendaViewResponse.Item toItem(AgendaItem.Entry item) {
        EntryDetails details = item.entry().getDetails();
        EntityReference linked = details.linkedEntity();
        return new AgendaViewResponse.Item(item.entry().getId().value(), "AGENDA", AgendaItemType.valueOf(item.entry().getType().name()),
                details.title(), item.startAt(), item.endAt(), details.allDay(), item.entry().isCompleted(), details.color(), details.label(),
                null, null, null, 0, linked == null ? null : linked.type(), linked == null ? null : linked.entityId(),
                item.seriesId() == null ? null : item.seriesId().value(), details.reminderMinutesBefore());
    }

    private static AgendaViewResponse.Item toItem(EventView event) {
        return new AgendaViewResponse.Item(event.id(), "GRESK_EVENT", AgendaItemType.GRESK_EVENT, event.title(), event.date(), null, false,
                false, null, null, event.genresText(), event.city(), event.venueName(), event.soldPercentage(), null, null, null, null);
    }

    private static String toText(Set<DayOfWeek> days) {
        return days.isEmpty() ? null : days.stream().map(DayOfWeek::name).sorted().collect(Collectors.joining(","));
    }
}
