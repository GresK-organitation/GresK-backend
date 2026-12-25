package com.gresk.modules.artist.infrastructure.persistence.adapter.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.NextGig;
import com.gresk.modules.artist.domain.port.out.profile.ArtistSummaryRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Una sola consulta para todos los artistas de la página. Lee tablas de event, booking y contract, siempre sin escribir. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistSummaryPersistenceAdapter implements ArtistSummaryRepository {

    private static final String SUMMARIES = """
            SELECT a.id, next.kind, next.ref_id, next.title, next.city, next.event_date AS next_date, last.event_date AS last_date,
                   (SELECT COUNT(*) FROM document_expiry_alert d
                     WHERE d.artist_id = a.id AND d.promoter_id = a.promoter_id AND NOT d.read) AS pending_alerts,
                   (SELECT COUNT(*) FROM contracts c
                     WHERE c.linked_artist_id = a.id AND c.promoter_id = a.promoter_id AND c.status IN ('DRAFT', 'SENT'))
                       AS open_contracts
            FROM artists a
            LEFT JOIN LATERAL (
                SELECT 'EVENT' AS kind, e.id AS ref_id, e.title, e.venue_city_snapshot AS city, e.event_date
                FROM event_artists ea JOIN events e ON e.id = ea.event_id
                WHERE ea.artist_id = a.id AND e.event_date >= :now AND e.status IN ('DRAFT', 'PUBLISHED', 'SOLD_OUT')
                UNION ALL
                SELECT 'BOOKING', b.id, b.venue_name, b.venue_city, b.event_date
                FROM bookings b
                WHERE b.artist_id = a.id AND b.event_date >= :now AND b.status IN ('HOLD_1', 'HOLD_2', 'CONFIRMED')
                ORDER BY event_date, kind DESC
                LIMIT 1
            ) next ON TRUE
            LEFT JOIN LATERAL (
                SELECT MAX(played.event_date) AS event_date
                FROM (SELECT e.event_date
                      FROM event_artists ea JOIN events e ON e.id = ea.event_id
                      WHERE ea.artist_id = a.id AND e.event_date < :now AND e.status IN ('PUBLISHED', 'SOLD_OUT', 'FINISHED')
                      UNION ALL
                      SELECT b.event_date
                      FROM bookings b
                      WHERE b.artist_id = a.id AND b.event_date < :now AND b.status = 'CONFIRMED') played
            ) last ON TRUE
            WHERE a.id IN (:ids)""";

    private final JdbcClient jdbc;

    @Override
    public Map<ArtistId, ArtistSummary> findByArtistIds(Collection<ArtistId> ids, Instant now) {
        Map<ArtistId, ArtistSummary> summaries = new HashMap<>();
        if (ids.isEmpty()) return summaries;
        jdbc.sql(SUMMARIES)
                .param("ids", ids.stream().map(ArtistId::value).toList())
                .param("now", Timestamp.from(now))
                .query((ResultSet row) -> {
                    summaries.put(ArtistId.of(row.getObject("id", UUID.class)), toSummary(row));
                });
        return summaries;
    }

    private static ArtistSummary toSummary(ResultSet row) throws SQLException {
        String kind = row.getString("kind");
        NextGig next = kind == null ? null : new NextGig(NextGig.Kind.valueOf(kind), row.getObject("ref_id", UUID.class),
                row.getString("title"), row.getString("city"), instant(row, "next_date"));
        return new ArtistSummary(next, instant(row, "last_date"), row.getInt("pending_alerts"), row.getInt("open_contracts"));
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        Timestamp value = row.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
