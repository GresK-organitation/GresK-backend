package com.gresk.modules.social.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_privacy_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPrivacySettingEntity {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
