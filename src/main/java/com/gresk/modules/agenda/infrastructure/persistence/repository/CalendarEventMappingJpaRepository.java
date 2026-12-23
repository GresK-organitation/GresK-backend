package com.gresk.modules.agenda.infrastructure.persistence.repository;

import com.gresk.modules.agenda.infrastructure.persistence.entity.CalendarEventMappingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalendarEventMappingJpaRepository extends JpaRepository<CalendarEventMappingEntity, UUID> {

    List<CalendarEventMappingEntity> findByAccountIdAndExternalEventIdIn(UUID accountId, Collection<String> externalEventIds);

    Optional<CalendarEventMappingEntity> findByAccountIdAndLocalEntryId(UUID accountId, UUID localEntryId);

    @Modifying
    @Query("DELETE FROM CalendarEventMappingEntity m WHERE m.accountId = :accountId AND m.localEntryId = :entryId")
    void deleteByEntry(@Param("accountId") UUID accountId, @Param("entryId") UUID entryId);

    @Modifying
    @Query("DELETE FROM CalendarEventMappingEntity m WHERE m.accountId = :accountId")
    void deleteByAccount(@Param("accountId") UUID accountId);
}
