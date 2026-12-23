package com.gresk.modules.agenda.infrastructure.persistence.repository;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.infrastructure.persistence.entity.CalendarSyncAccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalendarSyncAccountJpaRepository extends JpaRepository<CalendarSyncAccountEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM CalendarSyncAccountEntity a WHERE a.id = :id")
    Optional<CalendarSyncAccountEntity> findByIdForUpdate(@Param("id") UUID id);

    Optional<CalendarSyncAccountEntity> findFirstByPromoterIdAndProviderOrderByCreatedAtDesc(UUID promoterId, CalendarProvider provider);

    List<CalendarSyncAccountEntity> findByPromoterIdOrderByCreatedAt(UUID promoterId);

    @Query("SELECT a.id FROM CalendarSyncAccountEntity a WHERE a.status IN :statuses ORDER BY a.lastSyncedAt NULLS FIRST")
    List<UUID> findIdsByStatusIn(@Param("statuses") Collection<SyncStatus> statuses);

    Optional<CalendarSyncAccountEntity> findByWatchChannelId(String watchChannelId);

    Optional<CalendarSyncAccountEntity> findByMsSubscriptionId(String msSubscriptionId);
}
