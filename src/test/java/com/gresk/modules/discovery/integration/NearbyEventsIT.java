package com.gresk.modules.discovery.integration;

import com.gresk.modules.discovery.infrastructure.persistence.EventGeoQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.NearbyEventRow;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** La búsqueda de conciertos por cercanía lee los eventos con SQL propio: aquí se comprueba contra PostgreSQL. */
class NearbyEventsIT extends AbstractIntegrationTest {

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final Instant TOMORROW = Instant.now().plus(Duration.ofDays(1)).truncatedTo(ChronoUnit.SECONDS);

    @Autowired private JdbcTemplate jdbc;
    @Autowired private EventGeoQueryRepository events;

    @Test
    void filtraPorDistanciaGeneroYPrecio() {
        UUID near = event(20.0, 20.001);
        event(20.0, 20.5);

        assertThat(find("", null)).singleElement().satisfies(row -> {
            assertThat(row.eventId()).isEqualTo(near.toString());
            assertThat(row.eventDate()).isEqualTo(TOMORROW);
            assertThat(row.price()).isEqualByComparingTo("20");
            assertThat(row.distanceMeters()).isBetween(50.0, 150.0);
        });
        assertThat(find("INDIE,ROCK", new BigDecimal("20"))).hasSize(1);
        assertThat(find("JAZZ", null)).isEmpty();
        assertThat(find("", new BigDecimal("19.99"))).isEmpty();
    }

    private List<NearbyEventRow> find(String genres, BigDecimal maxPrice) {
        return events.findNearby(20, 20, 3000, 0.1, Instant.now(), TOMORROW.plusSeconds(60), genres, maxPrice);
    }

    private UUID event(double lat, double lng) {
        UUID artist = UUID.randomUUID();
        UUID event = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, 'Banda', 'Barcelona', 'a@test.com')", artist, PROMOTER);
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity,
                                    venue_name_snapshot, venue_latitude_snapshot, venue_longitude_snapshot)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', ?, 20, 'EUR', 100, 25, 'Sala', ?, ?)""", event, PROMOTER, Timestamp.from(TOMORROW), lat, lng);
        jdbc.update("INSERT INTO event_artists (event_id, artist_id, position) VALUES (?, ?, 0)", event, artist);
        jdbc.update("INSERT INTO event_genres (event_id, genre) VALUES (?, 'INDIE')", event);
        return event;
    }
}
