package com.gresk.modules.agenda.infrastructure.persistence.mapper;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.valueobject.EntityReference;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.infrastructure.persistence.entity.AgendaEntryEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AgendaEntryEntityMapper {

    public AgendaEntry toDomain(AgendaEntryEntity entity) {
        EntityReference linked = entity.getLinkedEntityType() == null || entity.getLinkedEntityId() == null ? null
                : new EntityReference(entity.getLinkedEntityType(), entity.getLinkedEntityId());
        return AgendaEntry.reconstitute()
                .id(new AgendaEntryId(entity.getId()))
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .type(entity.getType())
                .seriesId(entity.getSeriesId() == null ? null : new AgendaEntryId(entity.getSeriesId()))
                .exceptionDate(entity.getExceptionDate())
                .createdAt(entity.getCreatedAt())
                .details(new EntryDetails(entity.getTitle(), entity.getDescription(), entity.getStartAt(), entity.getEndAt(), entity.isAllDay(),
                        entity.getColor(), entity.getLabel(), linked, entity.getReminderMinutesBefore()))
                .recurrenceRule(entity.getRecurrenceFrequency() == null ? null : new RecurrenceRule(entity.getRecurrenceFrequency(),
                        entity.getRecurrenceInterval() == null ? 1 : entity.getRecurrenceInterval(), entity.getRecurrenceCount(),
                        entity.getRecurrenceUntil(), toDays(entity.getRecurrenceByDay()), entity.getRecurrenceByMonthDay()))
                .completed(entity.isCompleted())
                .cancelled(entity.isCancelled())
                .reminderSent(entity.isReminderSent())
                .build();
    }

    public AgendaEntryEntity toEntity(AgendaEntry entry) {
        EntryDetails details = entry.getDetails();
        AgendaEntryEntity.AgendaEntryEntityBuilder entity = AgendaEntryEntity.builder()
                .id(entry.getId().value())
                .promoterId(entry.getPromoterId().value())
                .type(entry.getType())
                .seriesId(entry.getSeriesId() == null ? null : entry.getSeriesId().value())
                .exceptionDate(entry.getExceptionDate())
                .cancelled(entry.isCancelled())
                .title(details.title())
                .description(details.description())
                .startAt(details.startAt())
                .endAt(details.endAt())
                .allDay(details.allDay())
                .color(details.color())
                .label(details.label())
                .completed(entry.isCompleted())
                .reminderMinutesBefore(details.reminderMinutesBefore())
                .reminderSent(entry.isReminderSent())
                .createdAt(entry.getCreatedAt())
                .updatedAt(Instant.now());
        if (details.linkedEntity() != null) {
            entity.linkedEntityType(details.linkedEntity().type()).linkedEntityId(details.linkedEntity().entityId());
        }
        RecurrenceRule rule = entry.getRecurrenceRule();
        if (rule != null) {
            entity.recurrenceFrequency(rule.frequency()).recurrenceInterval(rule.interval()).recurrenceCount(rule.count())
                    .recurrenceUntil(rule.until()).recurrenceByDay(toText(rule.byDay())).recurrenceByMonthDay(rule.byMonthDay());
        }
        return entity.build();
    }

    private static Set<DayOfWeek> toDays(String text) {
        if (text == null || text.isBlank()) return Set.of();
        return Arrays.stream(text.split(",")).map(String::trim).map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }

    private static String toText(Set<DayOfWeek> days) {
        return days.isEmpty() ? null : days.stream().map(DayOfWeek::name).sorted().collect(Collectors.joining(","));
    }
}
