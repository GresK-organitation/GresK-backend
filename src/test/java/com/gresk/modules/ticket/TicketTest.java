package com.gresk.modules.ticket;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.exception.ConflictException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

class TicketTest {

    private static final QrCode QR = QrCode.of("qr");

    private static Ticket reserved() {
        return Ticket.reserve(UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN);
    }

    private static Ticket in(TicketStatus status) {
        return Ticket.reconstitute(TicketId.generate(), UserId.of(UUID.randomUUID()), EventId.generate(),
                QR, status, ZonedDateTime.now(), null, BigDecimal.TEN);
    }

    @Test
    @DisplayName("De la reserva a la puerta: pendiente, pagada y usada")
    void recorridoCompleto() {
        Ticket ticket = reserved();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.PENDING_PAYMENT);
        assertThat(ticket.getQrCode()).isNull();

        ticket.confirmPayment(QR);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.PURCHASED);
        assertThat(ticket.getQrCode()).isEqualTo(QR);

        ticket.markAsUsed();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.USED);
        assertThat(ticket.getUsedAt()).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({"PENDING_PAYMENT", "PURCHASED"})
    void cancel_sinUsar_seCancela(TicketStatus status) {
        Ticket ticket = in(status);
        ticket.cancel();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.CANCELLED);
    }

    @ParameterizedTest(name = "{0} en {1} -> {2}")
    @CsvSource({
            "confirmar, PURCHASED, TICKET_PURCHASED",
            "confirmar, USED, TICKET_USED",
            "confirmar, CANCELLED, TICKET_CANCELLED",
            "usar, PENDING_PAYMENT, TICKET_PENDING_PAYMENT",
            "usar, USED, TICKET_ALREADY_USED",
            "usar, CANCELLED, TICKET_CANCELLED",
            "cancelar, USED, TICKET_USED",
            "cancelar, CANCELLED, TICKET_CANCELLED"
    })
    @DisplayName("Las transiciones ilegales se rechazan y no cambian el estado")
    void transicionIlegal_seRechaza(String accion, TicketStatus status, String code) {
        Ticket ticket = in(status);
        assertThatThrownBy(() -> {
            switch (accion) {
                case "confirmar" -> ticket.confirmPayment(QR);
                case "usar" -> ticket.markAsUsed();
                default -> ticket.cancel();
            }
        }).asInstanceOf(type(ConflictException.class)).extracting(ConflictException::getCode).isEqualTo(code);
        assertThat(ticket.getStatus()).isEqualTo(status);
    }
}
