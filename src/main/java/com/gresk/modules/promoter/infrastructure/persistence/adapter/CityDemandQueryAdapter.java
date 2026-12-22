package com.gresk.modules.promoter.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.CityDemandLead;
import com.gresk.modules.promoter.domain.port.out.CityDemandPort;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Modelo de lectura que cruza los votos de {@code discovery} con las reseñas verificadas de {@code review}. */
@Repository
@RequiredArgsConstructor
public class CityDemandQueryAdapter implements CityDemandPort {

    private static final String LEADS = """
            SELECT ds.artist_id, a.name, a.image_asset_id, ds.city_slug, MAX(ds.city) AS city, COUNT(*) AS votes,
                   COUNT(*) FILTER (WHERE EXISTS (
                       SELECT 1 FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id
                       WHERE r.user_id = ds.user_id AND ea.artist_id = ds.artist_id
                         AND r.attendance_verification = 'TICKET_VERIFIED')) AS verified
            FROM artist_demand_signals ds
            JOIN artists a ON a.id = ds.artist_id
            WHERE ds.status = 'ACTIVE' AND ds.city_slug = :city
            GROUP BY ds.artist_id, a.name, a.image_asset_id, ds.city_slug
            HAVING COUNT(*) >= :minVotes
            ORDER BY votes DESC, a.name
            LIMIT :limit""";

    private final JdbcClient jdbc;
    private final ImageUrlResolverPort images;

    @Override
    public List<CityDemandLead> findLeads(CitySlug city, int minVotes, int limit) {
        return jdbc.sql(LEADS).param("city", city.value()).param("minVotes", minVotes).param("limit", limit)
                .query((row, number) -> new CityDemandLead(row.getObject("artist_id", UUID.class), row.getString("name"),
                        images.resolveOrDefault(AssetId.of(row.getString("image_asset_id"))), row.getString("city_slug"),
                        row.getString("city"), row.getLong("votes"), row.getLong("verified")))
                .list();
    }

    @Override
    public long countLeads(CitySlug city) {
        return jdbc.sql("SELECT COUNT(DISTINCT artist_id) FROM artist_demand_signals WHERE status = 'ACTIVE' AND city_slug = :city")
                .param("city", city.value()).query(Long.class).single();
    }

    @Override
    public long countNewVotes(CitySlug city, Instant since) {
        return jdbc.sql("""
                        SELECT COUNT(*) FROM artist_demand_signals
                        WHERE status = 'ACTIVE' AND city_slug = :city AND first_raised_at >= :since""")
                .param("city", city.value()).param("since", Timestamp.from(since)).query(Long.class).single();
    }
}
