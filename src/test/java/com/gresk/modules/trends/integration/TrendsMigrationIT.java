package com.gresk.modules.trends.integration;

import com.gresk.support.SharedPostgres;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.assertj.core.api.Assertions.assertThat;

/** V120 sobre una base con crónicas anteriores. */
class TrendsMigrationIT {

    private static final String OLD_DATA = """
            INSERT INTO feed_sources (id, name, feed_url, status) VALUES (md5('f')::uuid, 'Medio', 'https://m.example/feed', 'APPROVED');
            INSERT INTO chronicles (id, feed_source_id, title, excerpt, link, guid, source_name, original_published_at, ingested_at) VALUES
                (gen_random_uuid(), md5('f')::uuid, 'normal',  'x', 'https://m.example/1', '1', 'Medio', '2026-01-01T00:00:00Z', '2026-01-02T00:00:00Z'),
                (gen_random_uuid(), md5('f')::uuid, 'futura',  'x', 'https://m.example/2', '2', 'Medio', '2099-01-01T00:00:00Z', '2026-01-02T00:00:00Z'),
                (gen_random_uuid(), md5('f')::uuid, 'peligro', 'x', 'javascript:alert(1)', '3', 'Medio', NULL,                   '2026-01-02T00:00:00Z');
            """;

    @Test
    void loQueNoEsUnaWebSeOcultaYNadaQuedaEnElFuturo() {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase("trends_v120"), SharedPostgres.CONTAINER.getUsername(),
                SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("119")).load().migrate();
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute(OLD_DATA);

        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("120")).load().migrate();

        assertThat(jdbc.queryForList("SELECT title || ' ' || status || ' ' || (original_published_at AT TIME ZONE 'UTC')::date FROM chronicles ORDER BY guid", String.class))
                .containsExactly("normal PUBLISHED 2026-01-01", "futura PUBLISHED 2026-01-02", "peligro HIDDEN 2026-01-02");
    }
}
