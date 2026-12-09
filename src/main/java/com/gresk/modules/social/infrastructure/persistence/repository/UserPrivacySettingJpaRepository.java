package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.infrastructure.persistence.entity.UserPrivacySettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserPrivacySettingJpaRepository extends JpaRepository<UserPrivacySettingEntity, UUID> {
}
