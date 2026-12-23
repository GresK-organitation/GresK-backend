package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.modules.discovery.domain.port.out.CityDemandThresholdRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional
public class CityDemandThresholdPersistenceAdapter implements CityDemandThresholdRepository {

    private final JdbcClient jdbc;

    @Override
    public boolean recordIfNew(CityDemandThreshold threshold) {
        return jdbc.sql("""
                        INSERT INTO artist_city_demand_thresholds (id, artist_id, city_slug, threshold, active_count_at_crossing, reached_at)
                        VALUES (:id, :artistId, :citySlug, :threshold, :activeVotes, :reachedAt)
                        ON CONFLICT (artist_id, city_slug, threshold) DO NOTHING""")
                .param("id", UUID.randomUUID())
                .param("artistId", threshold.artistId().value())
                .param("citySlug", threshold.citySlug().value())
                .param("threshold", threshold.threshold())
                .param("activeVotes", threshold.activeVotes())
                .param("reachedAt", Timestamp.from(threshold.reachedAt()))
                .update() > 0;
    }
}
