package com.gresk.modules.passport.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "digital_passports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalPassportEntity {

    @Id
    @Column(name = "user_id", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID userId;

    @Column(name = "current_level", nullable = false, length = 20)
    private String currentLevel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
