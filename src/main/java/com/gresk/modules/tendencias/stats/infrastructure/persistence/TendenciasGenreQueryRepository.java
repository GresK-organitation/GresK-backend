package com.gresk.modules.tendencias.stats.infrastructure.persistence;

import com.gresk.modules.tendencias.stats.application.dto.GenreCountRow;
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
public class TendenciasGenreQueryRepository {

    private final JdbcClient jdbc;

    /** Cuenta de eventos por género en una ventana temporal; se llama dos veces (actual y previa) desde el use case. */
    public List<GenreCountRow> countEventsByGenre(Instant from, Instant to) {
        return jdbc.sql("""
        SELECT eg.genre AS genre, COUNT(*) AS eventCount
        FROM events e
        JOIN event_genres eg ON eg.event_id = e.id
        WHERE e.status IN ('PUBLISHED', 'FINISHED')
          AND e.event_date BETWEEN :from AND :to
        GROUP BY eg.genre
        """)
                .param("from", Timestamp.from(from))
                .param("to", Timestamp.from(to))
                .query(GenreCountRow.class).list();
    }
}
