package com.gresk.modules.account.infrastructure.persistence.repository;

import com.gresk.modules.account.infrastructure.persistence.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    /** Solo el dato, sin cargar la entidad: así la lectura posterior al bloqueo no sale de la caché de sesión. */
    @Query("SELECT t.accountId FROM RefreshTokenEntity t WHERE t.tokenHash = :hash")
    Optional<UUID> findAccountIdByTokenHash(String hash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE RefreshTokenEntity t SET t.revokedAt = :now WHERE t.familyId = :familyId AND t.revokedAt IS NULL")
    void revokeFamily(UUID familyId, Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE RefreshTokenEntity t SET t.revokedAt = :now WHERE t.accountId = :accountId AND t.revokedAt IS NULL")
    void revokeByAccount(UUID accountId, Instant now);

    @Modifying
    @Query("DELETE FROM RefreshTokenEntity t WHERE t.expiresAt < :instant")
    int deleteExpiredBefore(Instant instant);
}
