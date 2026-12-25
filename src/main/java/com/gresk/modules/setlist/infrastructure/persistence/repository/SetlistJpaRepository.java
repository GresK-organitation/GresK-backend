package com.gresk.modules.setlist.infrastructure.persistence.repository;

import com.gresk.modules.setlist.infrastructure.persistence.entity.SetlistEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SetlistJpaRepository extends JpaRepository<SetlistEntity, UUID> {

    @Query("SELECT s FROM SetlistEntity s LEFT JOIN FETCH s.songs WHERE s.eventId = :eventId")
    Optional<SetlistEntity> findWithSongs(@Param("eventId") UUID eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SetlistEntity s WHERE s.eventId = :eventId")
    Optional<SetlistEntity> findWithLock(@Param("eventId") UUID eventId);

    /** Si dos personas proponen a la vez la primera canción, gana una y la otra se suma al mismo setlist. */
    @Modifying
    @Query(value = """
            INSERT INTO setlists (id, event_id, status, created_at, updated_at) VALUES (:id, :eventId, 'DRAFT', :now, :now)
            ON CONFLICT (event_id) DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("id") UUID id, @Param("eventId") UUID eventId, @Param("now") Instant now);
}
