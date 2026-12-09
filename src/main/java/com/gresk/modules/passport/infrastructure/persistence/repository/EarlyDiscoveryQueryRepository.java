package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.PassportStampEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface EarlyDiscoveryQueryRepository extends Repository<PassportStampEntity, UUID> {

    @Query(value = """
        SELECT EXISTS (
          SELECT 1 FROM user_artist_discovery d
          JOIN event_artists ea ON ea.artist_id = d.artist_id
          WHERE d.user_id = :userId AND ea.event_id = :eventId
            AND d.discovered_at < :eventDate
            AND d.size_tier_at_discovery IN ('SMALL', 'MICRO', 'NO_SPOTIFY')
        )
        """, nativeQuery = true)
    boolean existsUndergroundDiscoveryBefore(@Param("userId") UUID userId, @Param("eventId") UUID eventId,
                                             @Param("eventDate") Instant eventDate);
}
