package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemandHeatmapPersistenceAdapter implements DemandHeatmapPort {

    private static final String BY_CITY = """
            SELECT city_slug, MAX(city) AS display_name, MAX(country_code) AS country_code, AVG(latitude) AS latitude,
                   AVG(longitude) AS longitude, COUNT(*) AS active_count,
                   COUNT(*) FILTER (WHERE first_raised_at >= :recentSince) AS recent_count
            FROM artist_demand_signals
            WHERE artist_id = :artistId AND status = 'ACTIVE'
            GROUP BY city_slug
            HAVING COUNT(*) >= :minVotes
            ORDER BY active_count DESC, city_slug
            LIMIT :limit""";

    private static final String UNCATALOGUED = " FROM artist_demand_signals WHERE artist_id = :artistId AND status = 'ACTIVE' AND geo_city_id IS NULL ";

    private final JdbcClient jdbc;

    @Override
    public List<CityDemandTally> countByCity(ArtistId artistId, Instant recentSince, int minVotes, int limit) {
        return jdbc.sql(BY_CITY)
                .param("artistId", artistId.value())
                .param("recentSince", Timestamp.from(recentSince))
                .param("minVotes", minVotes)
                .param("limit", limit)
                .query(CityDemandTally.class).list();
    }

    @Override
    public long countUncatalogued(ArtistId artistId) {
        return jdbc.sql("SELECT COUNT(*)" + UNCATALOGUED).param("artistId", artistId.value()).query(Long.class).single();
    }

    @Override
    public List<String> findTopUncatalogued(ArtistId artistId, int limit) {
        return jdbc.sql("SELECT city_slug" + UNCATALOGUED + "GROUP BY city_slug ORDER BY COUNT(*) DESC, city_slug LIMIT :limit")
                .param("artistId", artistId.value()).param("limit", limit).query(String.class).list();
    }
}
