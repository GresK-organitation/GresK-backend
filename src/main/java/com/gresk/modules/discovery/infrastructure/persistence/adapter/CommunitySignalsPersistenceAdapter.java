package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.port.out.CommunitySignalsPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Cuenta directamente en las tablas de reseñas y diario: hacerlo por sus {@code api} obligaría a traer una lista de personas por artista. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommunitySignalsPersistenceAdapter implements CommunitySignalsPort {

    private static final String SQL = """
            WITH artist_reviews AS (
                SELECT r.user_id, r.attendance_verification = 'TICKET_VERIFIED' AS verified
                FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id
                WHERE ea.artist_id = :artistId AND r.status = 'PUBLISHED'
            )
            SELECT (SELECT COUNT(*) FROM artist_reviews) AS reviews,
                   (SELECT COUNT(DISTINCT user_id) FROM artist_reviews WHERE verified) AS verified_attendees,
                   (SELECT COUNT(*) FROM (
                        SELECT user_id FROM artist_reviews
                        UNION
                        SELECT user_id FROM journal_entries WHERE artist_id = :artistId
                        UNION
                        SELECT user_id FROM artist_demand_signals WHERE artist_id = :artistId AND status = 'ACTIVE'
                    ) people) AS known_by
            """;

    private final JdbcClient jdbc;

    @Override
    public CommunitySignals findSignals(ArtistId artistId) {
        return jdbc.sql(SQL).param("artistId", artistId.value())
                .query((row, n) -> new CommunitySignals(row.getInt("reviews"), row.getInt("verified_attendees"), row.getInt("known_by")))
                .single();
    }
}
