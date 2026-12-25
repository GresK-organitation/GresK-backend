package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.infrastructure.persistence.entity.UserPrivacySettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserPrivacySettingJpaRepository extends JpaRepository<UserPrivacySettingEntity, UUID> {

    @Query("SELECT s.userId FROM UserPrivacySettingEntity s WHERE s.isPrivate = true AND s.userId IN :ids")
    List<UUID> findPrivateIds(@Param("ids") Collection<UUID> userIds);

    /** La primera vez crea la fila. Va en una sola sentencia para que dos cambios a la vez no choquen. */
    @Modifying
    @Query(value = """
            INSERT INTO user_privacy_settings (user_id, is_private, updated_at) VALUES (:user, :isPrivate, :now)
            ON CONFLICT (user_id) DO UPDATE
            SET is_private = EXCLUDED.is_private, updated_at = EXCLUDED.updated_at, version = user_privacy_settings.version + 1""",
            nativeQuery = true)
    void upsert(@Param("user") UUID userId, @Param("isPrivate") boolean isPrivate, @Param("now") Instant now);
}
