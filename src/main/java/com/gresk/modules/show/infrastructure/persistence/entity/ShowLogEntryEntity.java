package com.gresk.modules.show.infrastructure.persistence.entity;

import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/** Se escribe una vez y no cambia: no necesita {@code @Version}. */
@Entity
@Table(name = "show_log_entries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShowLogEntryEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "show_id", nullable = false) private UUID showId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LogEntryType type;

    @Column private String actor;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(name = "related_party") private String relatedParty;

    @Column(name = "attachments", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String attachmentsJson;
}
