package com.gresk.modules.agenda.domain.model;

import com.gresk.modules.agenda.domain.exception.CalendarAccountAlreadyConnectedException;
import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.exception.CalendarSyncInProgressException;
import com.gresk.modules.agenda.domain.exception.CalendarSyncNotConnectedException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.SyncFailure;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalendarSyncAccountTest {

    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");
    private static final OAuthTokenRef TOKENS = new OAuthTokenRef("a", "r", NOW.plus(1, ChronoUnit.HOURS));

    private static CalendarSyncAccount connected() {
        return CalendarSyncAccount.connect(PromoterId.of(UUID.randomUUID()), CalendarProvider.GOOGLE, "yo@example.com", TOKENS, "secreto");
    }

    @Test
    @DisplayName("Dos sincronizaciones a la vez no; si la primera muere, la reserva caduca")
    void startSync_enMarcha_falla() {
        CalendarSyncAccount account = connected();
        account.startSync(NOW);
        assertThatThrownBy(() -> account.startSync(NOW.plusSeconds(60))).isInstanceOf(CalendarSyncInProgressException.class);
        account.startSync(NOW.plus(16, ChronoUnit.MINUTES));
        account.finishSync("s1", NOW);
        account.startSync(NOW);
        assertThat(account.getSyncToken()).isEqualTo("s1");
        assertThat(account.getLastSyncedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("Un fallo pasajero se sigue intentando; sin permiso hay que reconectar")
    void failSync_segunElFallo() {
        CalendarSyncAccount account = connected();
        account.failSync(SyncFailure.of(new CalendarProviderFailedException(CalendarProvider.GOOGLE, "500")));
        assertThat(account.getStatus()).isEqualTo(SyncStatus.ERROR);
        assertThat(account.canSync()).isTrue();
        account.startSync(NOW);
        account.finishSync("s2", NOW);
        assertThat(account.getStatus()).isEqualTo(SyncStatus.CONNECTED);
        assertThat(account.getLastError()).isNull();

        account.failSync(SyncFailure.of(new CalendarAuthorizationLostException(CalendarProvider.GOOGLE)));
        assertThat(account.getStatus()).isEqualTo(SyncStatus.TOKEN_EXPIRED);
        assertThatThrownBy(() -> account.startSync(NOW)).isInstanceOf(CalendarSyncNotConnectedException.class);
        assertThat(SyncFailure.of(new IllegalStateException())).isEqualTo(SyncFailure.UNEXPECTED);
    }

    @Test
    void reconnect_conservaElPuntoSoloSiEsLaMismaCuenta() {
        CalendarSyncAccount account = connected();
        account.finishSync("s1", NOW);
        assertThatThrownBy(() -> account.reconnect("yo@example.com", TOKENS, "x")).isInstanceOf(CalendarAccountAlreadyConnectedException.class);
        account.failSync(SyncFailure.AUTHORIZATION_LOST);
        account.reconnect("YO@example.com", TOKENS, "x");
        assertThat(account.getSyncToken()).isEqualTo("s1");
        account.failSync(SyncFailure.AUTHORIZATION_LOST);
        account.reconnect("otra@example.com", TOKENS, "x");
        assertThat(account.getSyncToken()).isNull();
    }

    @Test
    @DisplayName("Lo que termina después de desconectar no la revive")
    void disconnect_olvidaTodo() {
        CalendarSyncAccount account = connected();
        account.watchThrough(new WatchChannel("c", "r", NOW));
        account.startSync(NOW);
        account.disconnect();
        account.renewTokens(TOKENS);
        account.finishSync("s1", NOW);
        account.failSync(SyncFailure.UNEXPECTED);
        assertThat(account.getStatus()).isEqualTo(SyncStatus.DISCONNECTED);
        assertThat(account.getTokens()).isNull();
        assertThat(account.getSyncToken()).isNull();
        assertThat(account.getWatchChannel()).isNull();
    }

    @Test
    void needsWatch_siFaltaOCaducaPronto() {
        CalendarSyncAccount account = connected();
        assertThat(account.needsWatch(NOW)).isTrue();
        account.watchThrough(new WatchChannel("c", null, NOW.plusSeconds(1)));
        assertThat(account.needsWatch(NOW)).isFalse();
        assertThat(account.needsWatch(NOW.plusSeconds(2))).isTrue();
        assertThat(TOKENS.needsRefresh(NOW)).isFalse();
        assertThat(TOKENS.needsRefresh(NOW.plusSeconds(3560))).isTrue();
        assertThat(new OAuthTokenRef("a", "r", null).needsRefresh(NOW)).isTrue();
    }
}
