package com.gresk.modules.passport.infrastructure.persistence.entity;

import com.gresk.modules.passport.domain.model.LoyaltyLevel;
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

import java.util.UUID;

@Entity
@Table(name = "early_access_configs")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EarlyAccessConfigEntity {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(nullable = false)
    private boolean enabled;

    @Enumerated(EnumType.STRING)
    @Column(name = "min_level", nullable = false, length = 20)
    private LoyaltyLevel minLevel;

    @Column(nullable = false)
    private int quota;

    @Version
    private Long version;

    public void update(EarlyAccessConfigEntity changed) {
        enabled = changed.enabled;
        minLevel = changed.minLevel;
        quota = changed.quota;
    }
}
