package com.gresk.modules.passport.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Se escribe una vez y no cambia: por eso no lleva versión. */
@Entity
@Table(name = "early_access_redemptions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EarlyAccessRedemptionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "redeemed_at", nullable = false, updatable = false)
    private Instant redeemedAt;
}
