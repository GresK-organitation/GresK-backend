package com.gresk.modules.contract.integration;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** V80 sobre una base con datos anteriores: ningún ítem de hospitalidad se pierde. */
@Testcontainers
class UnifyRidersMigrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");

    @Test
    @DisplayName("La hospitalidad se une al rider técnico del artista, o pasa a ser un rider propio")
    void mergesHospitality() {
        var dataSource = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("79")).load().migrate();
        var jdbc = new JdbcTemplate(dataSource);

        UUID both = artist(jdbc, "Con los dos");
        UUID onlyHospitality = artist(jdbc, "Solo hospitalidad");
        UUID technical = rider(jdbc, "technical_riders", both, "Técnico", "now()");
        UUID newest = rider(jdbc, "hospitality_riders", both, "Hosp nueva", "now()");
        UUID older = rider(jdbc, "hospitality_riders", both, "Hosp vieja", "now() - interval '1 day'");
        UUID alone = rider(jdbc, "hospitality_riders", onlyHospitality, "Camerino", "now()");
        jdbc.update("UPDATE hospitality_riders SET additional_notes = 'Sin gluten' WHERE id = ?", newest);
        UUID item = item(jdbc, newest, "Agua");
        item(jdbc, older, "Fruta");
        item(jdbc, alone, "Toallas");

        Flyway.configure().dataSource(dataSource).load().migrate();

        assertThat(jdbc.queryForObject("SELECT rider_id FROM technical_rider_line_items WHERE id = ?", UUID.class, item))
                .isEqualTo(technical);
        assertThat(jdbc.queryForObject("SELECT hospitality_notes FROM technical_riders WHERE id = ?", String.class, technical))
                .isEqualTo("Sin gluten");
        assertThat(jdbc.queryForObject("SELECT name FROM technical_riders WHERE id = ?", String.class, older))
                .isEqualTo("Hosp vieja (hospitalidad)");
        assertThat(jdbc.queryForObject("SELECT name FROM technical_riders WHERE id = ?", String.class, alone))
                .isEqualTo("Camerino");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM technical_rider_line_items WHERE rider_id IN (?, ?, ?)",
                Integer.class, technical, older, alone)).isEqualTo(3);
    }

    private UUID artist(JdbcTemplate jdbc, String name) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact, fee) VALUES (?, ?, ?, 'Madrid, ES', 'a@test.com', '1')",
                id, PROMOTER, name);
        return id;
    }

    private UUID rider(JdbcTemplate jdbc, String table, UUID artist, String name, String updatedAt) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO " + table + " (id, artist_id, promoter_id, name, status, version, updated_at) "
                + "VALUES (?, ?, ?, ?, 'DRAFT', 1, " + updatedAt + ")", id, artist, PROMOTER, name);
        return id;
    }

    private UUID item(JdbcTemplate jdbc, UUID rider, String description) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO hospitality_rider_line_items (id, rider_id, category, description) VALUES (?, ?, 'CATERING', ?)",
                id, rider, description);
        return id;
    }
}
