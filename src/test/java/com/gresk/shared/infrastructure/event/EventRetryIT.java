package com.gresk.shared.infrastructure.event;

import com.gresk.modules.passport.application.usecase.RegisterCheckInService;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/** Lo que no termina de procesar quien escucha un evento queda guardado y se vuelve a entregar. */
class EventRetryIT extends AbstractIntegrationTest {

    @Autowired private ApplicationEventPublisher events;
    @Autowired private TransactionTemplate transaction;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EventRetryJob job;
    @MockitoBean private RegisterCheckInService registerCheckIn;

    private final TicketUsedEvent event = new TicketUsedEvent(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

    @AfterEach
    void sinEventosParaOtrosTests() {
        jdbc.update("DELETE FROM event_publication");
    }

    @Test
    @DisplayName("Si quien escucha falla, se reintenta y al procesarlo se borra")
    void fallaYSeReintenta() {
        publishFailing();
        job.retry();   // acaba de publicarse: puede que aún se esté procesando
        verify(registerCheckIn, after(500).times(1)).execute(any());

        age("1 hour");
        doNothing().when(registerCheckIn).execute(any());
        job.retry();
        verify(registerCheckIn, timeout(10_000).times(2)).execute(any());
        await().atMost(Duration.ofSeconds(10)).until(() -> pending() == 0);
    }

    @Test
    @DisplayName("Tras dos días fallando se deja de intentar, pero no se pierde")
    void seDejaDeIntentar() {
        publishFailing();
        age("3 days");
        job.retry();
        verify(registerCheckIn, after(500).times(1)).execute(any());
        assertThat(pending()).isEqualTo(1);
    }

    @Test
    @DisplayName("Si la transacción se deshace, el evento no queda guardado")
    void transaccionDeshecha() {
        transaction.executeWithoutResult(status -> {
            events.publishEvent(event);
            status.setRollbackOnly();
        });
        assertThat(pending()).isZero();
        verify(registerCheckIn, after(300).never()).execute(any());
    }

    private void publishFailing() {
        doThrow(new IllegalStateException("La base de datos no contesta")).when(registerCheckIn).execute(any());
        transaction.executeWithoutResult(status -> events.publishEvent(event));
        verify(registerCheckIn, timeout(10_000).times(1)).execute(any());
        assertThat(pending()).isEqualTo(1);
    }

    private void age(String interval) {
        jdbc.update("UPDATE event_publication SET publication_date = now() - CAST(? AS interval)", interval);
    }

    private int pending() {
        return jdbc.queryForObject("SELECT count(*) FROM event_publication WHERE serialized_event LIKE ?", Integer.class, "%" + event.ticketId() + "%");
    }
}
