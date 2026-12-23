package com.gresk.modules.social.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_privacy_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserPrivacySettingEntity {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;
}
