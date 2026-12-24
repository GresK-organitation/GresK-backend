package com.gresk.modules.email.integration;

import com.gresk.support.SharedPostgres;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** V119 sobre una base con datos anteriores: nada se pierde y lo que ya valía sigue valiendo. */
class EmailMigrationIT {

    private static final String OLD_DATA = """
            INSERT INTO events (id, title, promoter_id) VALUES (md5('e')::uuid, 'Festival', '11111111-1111-1111-1111-111111111101');
            INSERT INTO email_messages (id, promoter_id, message_id_external, from_address, processing_status, last_error, received_at, created_at) VALUES
                (md5('ok')::uuid, '11111111-1111-1111-1111-111111111101', 'm1', 'a@example.com', 'DONE', NULL, now(), now()),
                (md5('ko')::uuid, '11111111-1111-1111-1111-111111111101', 'm2', 'a@example.com', 'FAILED', '529 - {"error": "detalle del proveedor"}', now(), now());
            INSERT INTO email_rider_versions (id, event_id, version_number, rider_data, created_by, created_at)
                VALUES (md5('r')::uuid, md5('e')::uuid, 1, '{"pa": "10kW"}', 'AI', now());
            INSERT INTO promoter_gmail_tokens (promoter_id, access_token, refresh_token, last_history_id) VALUES ('11111111-1111-1111-1111-111111111101', 'x', 'y', 77);
            """;

    @Test
    void losDatosAnterioresSiguenValiendo() {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase("email_v119"), SharedPostgres.CONTAINER.getUsername(),
                SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("118")).load().migrate();
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute(OLD_DATA);

        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("119")).load().migrate();

        assertThat(jdbc.queryForList("SELECT message_id_external || ' ' || COALESCE(last_error, '-') || ' ' || (next_attempt_at IS NOT NULL) FROM email_messages ORDER BY 1",
                String.class)).containsExactly("m1 - false", "m2 UNEXPECTED true");
        assertThat(jdbc.queryForObject("SELECT confirmed_at = created_at FROM email_rider_versions", Boolean.class)).isTrue();
        assertThat(jdbc.queryForObject("SELECT status || ' ' || last_history_id FROM promoter_gmail_tokens", String.class)).isEqualTo("CONNECTED 77");
        // El mismo mensaje puede estar en el buzón de dos promotoras, pero no dos veces en el mismo
        String insert = "INSERT INTO email_messages (id, promoter_id, message_id_external, from_address, received_at, created_at) VALUES (gen_random_uuid(), '11111111-1111-1111-1111-11111111110%d', 'm1', 'a', now(), now())";
        jdbc.execute(insert.formatted(2));
        assertThatThrownBy(() -> jdbc.execute(insert.formatted(1))).isInstanceOf(DuplicateKeyException.class);
    }
}
