package com.gresk.modules.agenda.infrastructure.persistence.entity;

import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agenda_entries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AgendaEntryEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false, nullable = false, length = 20)
    private EntryType type;

    @Column(name = "series_id", updatable = false) private UUID seriesId;
    @Column(name = "exception_date", updatable = false) private Instant exceptionDate;
    @Column(name = "is_cancelled", updatable = false, nullable = false) private boolean cancelled;

    @Column(nullable = false) private String title;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(name = "start_at") private Instant startAt;
    @Column(name = "end_at") private Instant endAt;
    @Column(name = "all_day", nullable = false) private boolean allDay;
    @Column(length = 7) private String color;
    @Column(length = 100) private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "linked_entity_type", length = 20)
    private LinkedEntityType linkedEntityType;

    @Column(name = "linked_entity_id") private UUID linkedEntityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_frequency", length = 10)
    private RecurrenceFrequency recurrenceFrequency;

    @Column(name = "recurrence_interval") private Integer recurrenceInterval;
    @Column(name = "recurrence_count") private Integer recurrenceCount;
    @Column(name = "recurrence_until") private Instant recurrenceUntil;
    /** Nombres de {@link java.time.DayOfWeek} separados por comas. */
    @Column(name = "recurrence_by_day", length = 70) private String recurrenceByDay;
    @Column(name = "recurrence_by_month_day") private Integer recurrenceByMonthDay;

    @Column(nullable = false) private boolean completed;
    @Column(name = "reminder_minutes_before") private Integer reminderMinutesBefore;
    @Column(name = "reminder_sent", nullable = false) private boolean reminderSent;

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(AgendaEntryEntity changed) {
        title = changed.title;
        description = changed.description;
        startAt = changed.startAt;
        endAt = changed.endAt;
        allDay = changed.allDay;
        color = changed.color;
        label = changed.label;
        linkedEntityType = changed.linkedEntityType;
        linkedEntityId = changed.linkedEntityId;
        recurrenceFrequency = changed.recurrenceFrequency;
        recurrenceInterval = changed.recurrenceInterval;
        recurrenceCount = changed.recurrenceCount;
        recurrenceUntil = changed.recurrenceUntil;
        recurrenceByDay = changed.recurrenceByDay;
        recurrenceByMonthDay = changed.recurrenceByMonthDay;
        completed = changed.completed;
        reminderMinutesBefore = changed.reminderMinutesBefore;
        reminderSent = changed.reminderSent;
        updatedAt = changed.updatedAt;
    }
}
