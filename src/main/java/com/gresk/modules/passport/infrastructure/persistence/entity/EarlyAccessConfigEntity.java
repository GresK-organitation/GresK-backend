package com.gresk.modules.passport.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "early_access_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarlyAccessConfigEntity {

    @Id
    @Column(name = "event_id", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "min_level", nullable = false, length = 20)
    private String minLevel;

    @Column(nullable = false)
    private int quota;
}
