package com.gresk.modules.email.infrastructure.persistence.entity;

import com.gresk.modules.email.domain.model.valueobject.RiderDiff;
import com.gresk.modules.email.domain.model.valueobject.RiderVersionSource;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "email_rider_versions")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EmailRiderVersionEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "version_number", nullable = false, updatable = false)
    private int versionNumber;

    @Column(name = "source_email_id", updatable = false)
    private UUID sourceEmailId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rider_data", nullable = false, updatable = false, columnDefinition = "jsonb")
    private Map<String, Object> riderData;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "diff_from_prev", updatable = false, columnDefinition = "jsonb")
    private RiderDiff diffFromPrevious;

    @Enumerated(EnumType.STRING)
    @Column(name = "created_by", nullable = false, updatable = false, length = 20)
    private RiderVersionSource createdBy;

    @Column(updatable = false, columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    /** Copia lo que puede cambiar. */
    public void update(EmailRiderVersionEntity changed) {
        confirmedAt = changed.confirmedAt;
    }
}
