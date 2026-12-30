package com.gresk.modules.trends.infrastructure.persistence.adapter;

import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.model.GenreCount;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.model.VisitedVenue;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

/**
 * Lee con SQL propio, solo lectura, las tablas de {@code event}, {@code review}, {@code ticket} y {@code artist}. Son recuentos sobre
 * todos los datos de la aplicación: por la {@code api} de esos módulos habría que traerlos enteros para contarlos en memoria.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrendsQueryAdapter implements TrendsQueryPort {

    private static final String ANNOUNCED = "e.status IN ('PUBLISHED', 'SOLD_OUT', 'FINISHED')";
    private static final String VISIBLE_ARTIST = """
            NOT EXISTS (SELECT 1 FROM artist_explore_profile ep WHERE ep.artist_id = a.id AND ep.visible = false)""";

    private final JdbcClient jdbc;

    /** Una reseña es de la noche, no de una actuación: cuenta para todos los artistas del cartel. Solo las de quien entró. */
    @Override
    public List<RatedArtist> findTopRatedArtists(int minReviews, int limit) {
        return jdbc.sql("""
                        SELECT a.id AS artist_id, a.name AS artist_name, AVG(r.overall_rating) AS avg_rating, COUNT(*) AS review_count
                        FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id JOIN artists a ON a.id = ea.artist_id
                        WHERE r.status = 'PUBLISHED' AND r.attendance_verification = 'TICKET_VERIFIED' AND\s""" + VISIBLE_ARTIST + """

                        GROUP BY a.id, a.name HAVING COUNT(*) >= :minReviews
                        ORDER BY avg_rating DESC, review_count DESC, a.name, a.id LIMIT :limit""")
                .param("minReviews", minReviews).param("limit", limit)
                .query(RatedArtist.class).list();
    }

    /** Igual que en {@link #findTopRatedArtists}, una reseña cuenta para todo el cartel. */
    @Override
    public List<ReviewedArtist> findMostReviewedArtists(Period period, int limit) {
        return in(period, """
                SELECT a.id AS artist_id, a.name AS artist_name, COUNT(*) AS review_count
                FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id JOIN artists a ON a.id = ea.artist_id
                WHERE r.status = 'PUBLISHED' AND r.created_at >= :from AND r.created_at < :to AND\s""" + VISIBLE_ARTIST + """

                GROUP BY a.id, a.name
                ORDER BY review_count DESC, a.name, a.id LIMIT :limit""")
                .param("limit", limit).query(ReviewedArtist.class).list();
    }

    /** Agrupa por el nombre de la sala: los conciertos anteriores al catálogo de salas no tienen otra cosa. */
    @Override
    public List<VisitedVenue> findMostVisitedVenues(Period period, int limit) {
        return in(period, """
                SELECT MIN(TRIM(e.venue_name_snapshot)) AS venue_name, COUNT(*) AS attendee_count, COUNT(DISTINCT e.id) AS event_count
                FROM events e JOIN tickets t ON t.event_id = e.id AND t.status IN ('PURCHASED', 'USED')
                WHERE TRIM(e.venue_name_snapshot) <> '' AND e.event_date >= :from AND e.event_date < :to AND\s""" + ANNOUNCED + """

                GROUP BY LOWER(TRIM(e.venue_name_snapshot))
                ORDER BY attendee_count DESC, venue_name LIMIT :limit""")
                .param("limit", limit).query(VisitedVenue.class).list();
    }

    @Override
    public List<DiscussedEvent> findMostDiscussedEvents(Period period, int limit) {
        return in(period, """
                SELECT e.id AS event_id, e.title AS event_title, COUNT(*) AS review_count
                FROM reviews r JOIN events e ON e.id = r.event_id
                WHERE r.status = 'PUBLISHED' AND r.created_at >= :from AND r.created_at < :to
                GROUP BY e.id, e.title
                ORDER BY review_count DESC, e.title, e.id LIMIT :limit""")
                .param("limit", limit).query(DiscussedEvent.class).list();
    }

    @Override
    public List<SoldEvent> findHighestSellThrough(Period period, int limit) {
        return in(period, """
                SELECT e.id AS event_id, e.title AS event_title,
                       (e.total_capacity - e.available_capacity) * 100.0 / e.total_capacity AS sell_through_percent
                FROM events e
                WHERE e.total_capacity > 0 AND e.event_date >= :from AND e.event_date < :to AND\s""" + ANNOUNCED + """

                ORDER BY sell_through_percent DESC, e.total_capacity DESC, e.title, e.id LIMIT :limit""")
                .param("limit", limit).query(SoldEvent.class).list();
    }

    @Override
    public List<GenreCount> countEventsByGenre(Period period) {
        return in(period, """
                SELECT eg.genre, COUNT(*) AS event_count
                FROM events e JOIN event_genres eg ON eg.event_id = e.id
                WHERE e.event_date >= :from AND e.event_date < :to AND\s""" + ANNOUNCED + """

                GROUP BY eg.genre""")
                .query(GenreCount.class).list();
    }

    private JdbcClient.StatementSpec in(Period period, String sql) {
        return jdbc.sql(sql).param("from", Timestamp.from(period.from())).param("to", Timestamp.from(period.to()));
    }
}
