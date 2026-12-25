package com.gresk.modules.rider.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "rider_alerts")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RiderAlertEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(name = "event_id", updatable = false, nullable = false) private UUID eventId;
    @Column(name = "rider_id", updatable = false, nullable = false) private UUID riderId;
    @Column(updatable = false, nullable = false, columnDefinition = "TEXT") private String message;
    @Column(nullable = false) private boolean read;

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;

    public void update(RiderAlertEntity changed) {
        read = changed.read;
    }
}
