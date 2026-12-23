package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.ArtistDiscoveryProfileEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/** Lee los sellos de pasaporte activos cruzados con el cartel — vive en `discovery` para no invertir dependencias. */
public interface DiscoveryAttendanceQueryRepository extends Repository<ArtistDiscoveryProfileEntity, UUID> {

    @Query(value = """
        SELECT CAST(ea.artist_id AS varchar) AS artistId, ps.event_date AS eventDate
        FROM passport_stamps ps
        JOIN event_artists ea ON ea.event_id = ps.event_id
        WHERE ps.user_id = :userId AND ps.status = 'ACTIVE'
        """, nativeQuery = true)
    List<AttendanceRow> findAttendances(@Param("userId") UUID userId);

    interface AttendanceRow {
        String getArtistId();
        java.time.Instant getEventDate();
    }
}
