package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.DemandSignalEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Agrega señales de demanda ACTIVAS por ciudad para el heatmap geográfico
 * de un artista. Vive en `discovery` — mismo criterio que
 * CommunitySignalsQueryRepository.
 */
public interface DemandHeatmapQueryRepository extends Repository<DemandSignalEntity, UUID> {

    @Query(value = """
        SELECT ds.city_slug AS citySlug,
               MAX(ds.city) AS displayName,
               MAX(ds.country_code) AS countryCode,
               AVG(ds.latitude) AS latitude,
               AVG(ds.longitude) AS longitude,
               COUNT(*) AS activeCount,
               COUNT(*) FILTER (WHERE ds.first_raised_at >= :since) AS recentCount
        FROM artist_demand_signals ds
        WHERE ds.artist_id = :artistId AND ds.status = 'ACTIVE'
        GROUP BY ds.city_slug
        HAVING COUNT(*) >= :minVotes
        ORDER BY activeCount DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<CityDemandRow> aggregateByCity(@Param("artistId") UUID artistId, @Param("since") Instant since,
                                         @Param("minVotes") int minVotes, @Param("limit") int limit);

    @Query(value = """
        SELECT COUNT(*) FROM artist_demand_signals
        WHERE artist_id = :artistId AND status = 'ACTIVE' AND geo_city_id IS NULL
        """, nativeQuery = true)
    long countUnresolved(@Param("artistId") UUID artistId);

    @Query(value = """
        SELECT city_slug FROM artist_demand_signals
        WHERE artist_id = :artistId AND status = 'ACTIVE' AND geo_city_id IS NULL
        GROUP BY city_slug
        ORDER BY COUNT(*) DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<String> topUnresolvedSlugs(@Param("artistId") UUID artistId, @Param("limit") int limit);
}
