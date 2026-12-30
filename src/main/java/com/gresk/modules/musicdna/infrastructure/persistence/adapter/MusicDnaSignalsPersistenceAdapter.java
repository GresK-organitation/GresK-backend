package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaSignals;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Cuenta en las tablas de reseñas y de diario, solo para leer: pedirlo a esos módulos sería traerse todo lo que ha escrito cada persona. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MusicDnaSignalsPersistenceAdapter implements MusicDnaSignalsPort {

    private static final String REVIEWS = """
            SELECT count(*) AS total,
                   count(*) FILTER (WHERE r.comment <> '') AS written,
                   coalesce(sum((SELECT count(*) FROM review_likes l WHERE l.review_id = r.id)), 0) AS likes,
                   count(*) FILTER (WHERE e.venue_city_snapshot = u.city) AS local
            FROM reviews r JOIN events e ON e.id = r.event_id JOIN users u ON u.id = r.user_id
            WHERE r.user_id = :userId""";

    private static final String JOURNAL = """
            SELECT count(*) AS total,
                   count(*) FILTER (WHERE j.notes <> '') AS written,
                   coalesce(sum(jsonb_array_length(j.rating_criteria)), 0) AS criteria,
                   count(*) FILTER (WHERE j.city = u.city) AS local
            FROM journal_entries j JOIN users u ON u.id = j.user_id
            WHERE j.user_id = :userId""";

    private static final String REPEATED_GENRES = """
            SELECT count(*) FROM (
                SELECT genre FROM (
                    SELECT g.genre FROM reviews r JOIN event_genres g ON g.event_id = r.event_id WHERE r.user_id = :userId
                    UNION ALL
                    SELECT genre FROM journal_entries WHERE user_id = :userId AND genre IS NOT NULL) documented
                GROUP BY genre HAVING count(*) >= 2) repeated""";

    /** De lo importado en bloque al diario solo se creen los últimos cinco años. */
    private static final String OLDEST_CONCERT = """
            SELECT min(date) FROM (
                SELECT (e.event_date AT TIME ZONE 'Europe/Madrid')::date AS date
                FROM reviews r JOIN events e ON e.id = r.event_id WHERE r.user_id = :userId
                UNION ALL
                SELECT CASE WHEN source = 'BULK_IMPORT' THEN greatest(approx_date, (current_date - INTERVAL '5 years')::date)
                            ELSE approx_date END
                FROM journal_entries WHERE user_id = :userId) documented""";

    private static final String ACTIVE_USERS = """
            SELECT user_id FROM reviews WHERE created_at >= :since
            UNION
            SELECT user_id FROM journal_entries WHERE created_at >= :since""";

    private final JdbcClient jdbc;
    private final UserApi users;

    private record Reviews(long total, long written, long likes, long local) {}

    private record Journal(long total, long written, long criteria, long local) {}

    @Override
    public MusicDnaSignals findSignals(UserId userId) {
        Instant userCreatedAt = users.get(userId.value()).createdAt();
        Reviews reviews = of(REVIEWS, userId).query(Reviews.class).single();
        Journal journal = of(JOURNAL, userId).query(Journal.class).single();
        int repeatedGenres = of(REPEATED_GENRES, userId).query(Integer.class).single();
        LocalDate oldest = of(OLDEST_CONCERT, userId).query((row, n) -> Optional.ofNullable(row.getObject(1, LocalDate.class))).single().orElse(null);
        return new MusicDnaSignals(reviews.total(), journal.total(), reviews.written(), journal.written(), reviews.likes(),
                journal.criteria(), repeatedGenres, reviews.local(), journal.local(), oldest, userCreatedAt);
    }

    private JdbcClient.StatementSpec of(String sql, UserId userId) {
        return jdbc.sql(sql).param("userId", userId.value());
    }

    @Override
    public List<UserId> findUsersActiveSince(Instant since) {
        return jdbc.sql(ACTIVE_USERS).param("since", Timestamp.from(since)).query((row, n) -> UserId.of(row.getObject(1, UUID.class))).list();
    }
}
