package com.gresk.modules.logistics.integration;

import com.gresk.support.SharedPostgres;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** V114 sobre una base con datos anteriores: cada fila recibe su sitio dentro de su gira. */
class LogisticsOrderMigrationIT {

    @Test
    @DisplayName("Los contactos que ya había conservan su orden, gira a gira")
    void numeraLoQueYaHabia() {
        var dataSource = new DriverManagerDataSource(SharedPostgres.createEmptyDatabase("logistics_order"),
                SharedPostgres.CONTAINER.getUsername(), SharedPostgres.CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).target(MigrationVersion.fromVersion("113")).load().migrate();
        var jdbc = new JdbcTemplate(dataSource);
        UUID first = tour(jdbc);
        UUID second = tour(jdbc);
        for (String name : List.of("Zoe", "Ana", "Leo")) {
            for (UUID tour : List.of(first, second)) {
                jdbc.update("INSERT INTO tour_emergency_contacts (tour_id, contact_name, contact_phone) VALUES (?, ?, '600')", tour, name);
            }
        }

        Flyway.configure().dataSource(dataSource).load().migrate();

        for (UUID tour : List.of(first, second)) {
            assertThat(jdbc.queryForList("SELECT contact_name || position FROM tour_emergency_contacts WHERE tour_id = ? ORDER BY position",
                    String.class, tour)).containsExactly("Zoe0", "Ana1", "Leo2");
        }
        assertThat(jdbc.queryForObject("SELECT version FROM tours WHERE id = ?", Long.class, first)).isZero();
    }

    private static UUID tour(JdbcTemplate jdbc) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tours (id, promoter_id, artist_id, name, start_date, end_date, status) "
                + "VALUES (?, ?, ?, 'Gira', '2027-03-01', '2027-03-10', 'PLANNED')", id, UUID.randomUUID(), UUID.randomUUID());
        return id;
    }
}
