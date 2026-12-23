package com.gresk.modules.agenda.infrastructure.persistence.entity;

import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Sin {@code @Version}: solo la cambia la sincronización de su cuenta, que va de una en una. */
@Entity
@Table(name = "calendar_event_mappings")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CalendarEventMappingEntity {

    public static final String AGENDA_ENTRY = "AGENDA_ENTRY";

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "sync_account_id", updatable = false, nullable = false) private UUID accountId;
    @Column(name = "local_entry_id", updatable = false, nullable = false) private UUID localEntryId;
    @Column(name = "local_type", updatable = false, nullable = false, length = 20) private String localType;
    @Column(name = "external_event_id", updatable = false, nullable = false) private String externalEventId;
    @Column(name = "external_etag") private String externalVersion;
    @Column(name = "last_pushed_at") private Instant lastPushedAt;
    @Column(name = "last_pulled_at") private Instant lastPulledAt;

    public void update(CalendarEventMapping changed) {
        externalVersion = changed.externalVersion();
        lastPushedAt = changed.lastPushedAt();
        lastPulledAt = changed.lastPulledAt();
    }
}
