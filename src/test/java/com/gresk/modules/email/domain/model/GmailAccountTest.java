package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class GmailAccountTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    private final GmailAccount account = EmailFixtures.account(100L);

    @Test
    void unAvisoRepetidoOAntiguoNoTraeNadaNuevo() {
        assertThat(account.notify(120)).isTrue();
        account.finishSync(120L, NOW);

        assertThat(account.notify(120)).isFalse();
        assertThat(account.notify(90)).isFalse();
        assertThat(account.notify(121)).isTrue();
    }

    @Test
    void seSincronizaUnaVezALaVezYLaReservaCaduca() {
        assertThat(account.startSync(NOW)).isTrue();
        assertThat(account.startSync(NOW.plusSeconds(60))).isFalse();
        assertThat(account.startSync(NOW.plusSeconds(3600))).isTrue();
    }

    @Test
    void siFallaLaPosicionNoAvanza() {
        account.startSync(NOW);
        account.failSync(GmailSyncFailure.GMAIL_UNAVAILABLE);

        assertThat(account.getLastHistoryId()).isEqualTo(100L);
        assertThat(account.getStatus()).isEqualTo(GmailStatus.ERROR);
        assertThat(account.startSync(NOW)).isTrue();
        account.finishSync(110L, NOW);
        assertThat(account.getStatus()).isEqualTo(GmailStatus.CONNECTED);
        assertThat(account.getLastError()).isNull();
        account.finishSync(105L, NOW);
        assertThat(account.getLastHistoryId()).isEqualTo(110L);
    }

    @Test
    void sinPermisoNoSeSincronizaHastaVolverAConectar() {
        account.failSync(GmailSyncFailure.AUTHORIZATION_LOST);

        assertThat(account.canSync()).isFalse();
        assertThat(account.startSync(NOW)).isFalse();
        assertThat(account.needsWatch(NOW)).isFalse();
        account.failSync(GmailSyncFailure.UNEXPECTED);
        assertThat(account.getStatus()).isEqualTo(GmailStatus.EXPIRED);

        account.reconnect(EmailFixtures.TOKENS);
        assertThat(account.canSync()).isTrue();
        assertThat(account.getLastHistoryId()).isEqualTo(100L);
    }

    @Test
    void losAvisosSeRenuevanAntesDeQueCaduquen() {
        assertThat(account.needsWatch(NOW)).isTrue();
        account.watchedUntil(NOW.plusSeconds(100));
        assertThat(account.needsWatch(NOW)).isFalse();
        assertThat(account.needsWatch(NOW.plusSeconds(200))).isTrue();
    }

    @Test
    void lasCredencialesSeRenuevanUnPocoAntesYNoSeImprimen() {
        GmailTokens tokens = new GmailTokens("secreto-a", "secreto-r", NOW.plusSeconds(60));
        assertThat(tokens.needsRefresh(NOW)).isTrue();
        assertThat(tokens.needsRefresh(NOW.minusSeconds(3600))).isFalse();
        assertThat(new GmailTokens("a", "r", null).needsRefresh(NOW)).isTrue();
        assertThat(tokens.toString()).doesNotContain("secreto");
    }
}
