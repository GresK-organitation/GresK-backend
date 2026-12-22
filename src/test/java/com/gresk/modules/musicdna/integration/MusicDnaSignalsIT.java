package com.gresk.modules.musicdna.integration;

import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MusicDnaSignalsIT extends AbstractIntegrationTest {

    private static final UUID SEEDED_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");

    @Autowired private MusicDnaSignalsPort signals;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("Las reseñas de conciertos en la ciudad del fan cuentan como locales")
    void locales() {
        UUID user = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", user, user + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Fan', 'Girona')", user, user, user + "@example.com");
        review(user, "Girona", "Muy bien");
        review(user, "Madrid", null);

        MusicDnaSignals found = signals.findSignals(UserId.of(user));

        assertThat(found.reviewCount()).isEqualTo(2);
        assertThat(found.reviewLocalMatches()).isEqualTo(1);
        assertThat(found.userCreatedAt()).isNotNull();
    }

    private void review(UUID user, String city, String comment) {
        UUID event = UUID.randomUUID();
        UUID ticket = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, amount, currency, total_capacity, available_capacity, event_date, venue_city_snapshot)
                VALUES (?, 'Concierto', ?, 'PUBLISHED', 20, 'EUR', 10, 10, now() - interval '3 days', ?)""", event, SEEDED_PROMOTER, city);
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, 'USED', now(), 20)",
                ticket, user, event, ticket.toString());
        jdbc.update("""
                INSERT INTO reviews (id, user_id, event_id, ticket_id, artist_rating, sound_rating, ambience_rating, venue_rating,
                                     setlist_rating, overall_rating, comment, created_at, updated_at)
                VALUES (?, ?, ?, ?, 5, 5, 5, 5, 5, 5, ?, now(), now())""", UUID.randomUUID(), user, event, ticket, comment);
    }
}
