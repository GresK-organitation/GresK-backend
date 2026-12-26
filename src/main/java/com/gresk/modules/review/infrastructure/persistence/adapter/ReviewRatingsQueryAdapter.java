package com.gresk.modules.review.infrastructure.persistence.adapter;

import com.gresk.modules.review.domain.model.ReviewRatings;
import com.gresk.modules.review.domain.port.out.ReviewRatingsQueryPort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Une las reseñas con el cartel de cada evento ({@code event_artists}) en SQL: es una media sobre muchos eventos. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewRatingsQueryAdapter implements ReviewRatingsQueryPort {

    private static final String AVERAGES = """
            COUNT(*) AS review_count, AVG(r.artist_rating) AS artist, AVG(r.sound_rating) AS sound, AVG(r.ambience_rating) AS ambience,
            AVG(r.venue_rating) AS venue, AVG(r.setlist_rating) AS setlist, AVG(r.overall_rating) AS overall
            """;

    /** Las de quien entró de verdad. */
    private static final String VERIFIED = "r.attendance_verification = 'TICKET_VERIFIED'";
    private static final String COUNTED = "r.status = 'PUBLISHED' AND " + VERIFIED;

    private final JdbcClient jdbc;

    @Override
    public ReviewRatings ofArtist(ArtistId artistId) {
        return jdbc.sql("SELECT " + AVERAGES + """
                        FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id
                        WHERE ea.artist_id = :artistId AND\s""" + COUNTED)
                .param("artistId", artistId.value())
                .query((row, n) -> toRatings(row)).single();
    }

    @Override
    public Map<EventId, ReviewRatings> ofEvents(Collection<EventId> eventIds) {
        Map<EventId, ReviewRatings> ratings = new HashMap<>();
        jdbc.sql("SELECT r.event_id, " + AVERAGES + "FROM reviews r WHERE r.event_id IN (:eventIds) AND " + COUNTED + " GROUP BY r.event_id")
                .param("eventIds", eventIds.stream().map(EventId::value).toList())
                .query(row -> {
                    ratings.put(new EventId(row.getObject("event_id", UUID.class)), toRatings(row));
                });
        return ratings;
    }

    @Override
    public double averageArtistRating(ArtistId artistId) {
        return jdbc.sql("""
                        SELECT COALESCE(AVG(r.artist_rating), 0) FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id
                        WHERE ea.artist_id = :artistId AND\s""" + VERIFIED)
                .param("artistId", artistId.value()).query(Double.class).single();
    }

    /** Sin reseñas las medias son NULL, que {@code getDouble} lee como cero. */
    private static ReviewRatings toRatings(ResultSet row) throws SQLException {
        return new ReviewRatings(row.getInt("review_count"), row.getDouble("artist"), row.getDouble("sound"), row.getDouble("ambience"),
                row.getDouble("venue"), row.getDouble("setlist"), row.getDouble("overall"));
    }
}
