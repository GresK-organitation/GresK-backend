package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class HandleCalendarWebhookServiceTest {

    private final CalendarSyncAccountRepository accounts = mock(CalendarSyncAccountRepository.class);
    private final CalendarSyncLauncher launcher = mock(CalendarSyncLauncher.class);
    private final HandleCalendarWebhookService service = new HandleCalendarWebhookService(accounts, launcher);

    @Test
    void conElSecretoDeLaCuentaLanzaLaSincronizacion() {
        givenGoogleChannel("canal", "secreto");
        service.execute(new HandleCalendarWebhookCommand("canal", "GOOGLE", "secreto"));
        verify(launcher).launch(any());
    }

    @Test
    void conOtroSecretoSinElOConUnCanalDesconocidoSeRechaza() {
        givenGoogleChannel("canal", "secreto");
        assertRejected("canal", "otro");
        assertRejected("canal", null);
        assertRejected("desconocido", "secreto");
        verifyNoInteractions(launcher);
    }

    private void givenGoogleChannel(String channel, String secret) {
        CalendarSyncAccount account = mock(CalendarSyncAccount.class, RETURNS_DEEP_STUBS);
        when(account.getClientStateSecret()).thenReturn(secret);
        when(accounts.findByGoogleWatchChannelId(any())).thenReturn(Optional.empty());
        when(accounts.findByGoogleWatchChannelId(channel)).thenReturn(Optional.of(account));
    }

    private void assertRejected(String channel, String secret) {
        assertThatThrownBy(() -> service.execute(new HandleCalendarWebhookCommand(channel, "GOOGLE", secret)))
                .isInstanceOf(InvalidWebhookCredentialsException.class);
    }
}
