package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.domain.exception.InvalidFeedSourceException;
import com.gresk.modules.trends.domain.exception.InvalidFeedSourceTransitionException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeedSourceTest {

    private static final Instant NOW = Instant.parse("2026-12-24T10:00:00Z");
    private static final String FEED = "https://medio.example/feed";
    private static final UUID ADMIN = UUID.randomUUID();

    private final FeedSource source = FeedSource.register("Medio", FEED, null, NOW);

    @Test
    void registrar_quedaPendiente() {
        assertThat(source.getStatus()).isEqualTo(FeedSourceStatus.PENDING_APPROVAL);
        assertThat(source.isApproved()).isFalse();
        assertThat(source.getReviewedAt()).isNull();
    }

    @Test
    void registrar_conDatosQueNoValen_falla() {
        assertThatThrownBy(() -> FeedSource.register(" ", FEED, null, NOW)).isInstanceOf(InvalidFeedSourceException.class);
        assertThatThrownBy(() -> FeedSource.register(null, FEED, null, NOW)).isInstanceOf(InvalidFeedSourceException.class);
        assertThatThrownBy(() -> FeedSource.register("Medio", "file:///etc/passwd", null, NOW)).isInstanceOf(InvalidFeedSourceException.class);
        assertThatThrownBy(() -> FeedSource.register("Medio", FEED, "javascript:alert(1)", NOW)).isInstanceOf(InvalidFeedSourceException.class);
    }

    @Test
    void aprobar_apuntaQuienYCuando_yRepetirloNoCambiaNada() {
        source.approve(ADMIN, NOW);
        source.approve(UUID.randomUUID(), NOW.plusSeconds(60));

        assertThat(source.isApproved()).isTrue();
        assertThat(source.getReviewedBy()).isEqualTo(ADMIN);
        assertThat(source.getReviewedAt()).isEqualTo(NOW);
    }

    @Test
    void rechazar_soloUnaVez_yDespuesSePuedeAprobar() {
        source.reject(ADMIN, NOW);
        assertThatThrownBy(() -> source.reject(ADMIN, NOW)).isInstanceOf(InvalidFeedSourceTransitionException.class);

        source.approve(ADMIN, NOW);
        assertThat(source.isApproved()).isTrue();
    }
}
