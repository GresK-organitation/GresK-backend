package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessConfigEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface EarlyAccessConfigJpaRepository extends JpaRepository<EarlyAccessConfigEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM EarlyAccessConfigEntity c WHERE c.eventId = :event")
    Optional<EarlyAccessConfigEntity> lockByEventId(@Param("event") UUID eventId);
}
