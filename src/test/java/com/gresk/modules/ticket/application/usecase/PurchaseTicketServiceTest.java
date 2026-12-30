package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.event.api.ReservedSeatView;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import com.gresk.modules.ticket.application.command.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.dto.PurchasedTicket;
import com.gresk.modules.ticket.domain.exception.DuplicateTicketException;
import com.gresk.modules.ticket.domain.exception.EarlyAccessRequiredException;
import com.gresk.modules.ticket.domain.exception.PaymentFailedException;
import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import com.gresk.modules.ticket.infrastructure.adapter.qr.ZXingQrCodeGenerator;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Compra y expiración con los puertos falsos en memoria. */
class PurchaseTicketServiceTest {

    private final UUID user = UUID.randomUUID();
    private final UUID event = UUID.randomUUID();

    private final InMemoryTickets tickets = new InMemoryTickets();
    private final FakeSeats seats = new FakeSeats();
    private final FakeGateway gateway = new FakeGateway();
    private boolean canBuy = true;
    private final List<Object> published = new ArrayList<>();
    private final TicketReservationService reservations =
            new TicketReservationService(tickets, seats, (who, concert) -> canBuy, new ZXingQrCodeGenerator(), published::add);
    private final PurchaseTicketService purchase = new PurchaseTicketService(reservations, gateway);
    private final ExpirePendingTicketsService expire = new ExpirePendingTicketsService(tickets, reservations);

    private PurchasedTicket buy() {
        return purchase.execute(new PurchaseTicketCommand(user, event, null));
    }

    private List<Ticket> mine() {
        return tickets.findByUser(UserId.of(user), PageQuery.of(0, 100)).content();
    }

    @Test
    @DisplayName("Con el pago correcto la entrada vale, su QR lleva su id y se publica el evento")
    void pagoCorrecto_confirmaYPublica() {
        PurchasedTicket result = buy();

        Ticket ticket = result.ticket();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.PURCHASED);
        assertThat(ticket.getQrCode().value()).isEqualTo(ticket.getId().value().toString());
        assertThat(ticket.getPricePaid()).isEqualByComparingTo("15.50");
        assertThat(result.paymentMode()).isEqualTo(PaymentMode.SIMULATED);
        assertThat(gateway.charged).containsExactly(ticket.getId());
        assertThat(seats.taken).isEqualTo(1);
        assertThat(published).singleElement().isInstanceOfSatisfying(TicketPurchasedEvent.class,
                e -> assertThat(e.ticketId()).isEqualTo(ticket.getId().value()));
    }

    @Test
    @DisplayName("Mientras se cobra, la entrada está pendiente y la plaza ocupada")
    void duranteElCobro_estaPendiente() {
        gateway.outcome = () -> {
            assertThat(mine()).singleElement().extracting(Ticket::getStatus).isEqualTo(TicketStatus.PENDING_PAYMENT);
            assertThat(seats.taken).isEqualTo(1);
            return new PaymentResult(true, "tx");
        };
        buy();
    }

    @Test
    @DisplayName("Si el pago se rechaza, se libera la plaza, no se publica nada y se puede volver a comprar")
    void pagoRechazado_liberaLaPlaza() {
        gateway.outcome = () -> new PaymentResult(false, null);
        assertThatThrownBy(this::buy).isInstanceOf(PaymentFailedException.class);

        assertThat(seats.taken).isZero();
        assertThat(mine()).singleElement().extracting(Ticket::getStatus).isEqualTo(TicketStatus.CANCELLED);
        assertThat(published).isEmpty();

        gateway.outcome = () -> new PaymentResult(true, "tx");
        assertThat(buy().ticket().getStatus()).isEqualTo(TicketStatus.PURCHASED);
    }

    @Test
    @DisplayName("Si la pasarela se cae, es como un pago rechazado")
    void pasarelaCaida_liberaLaPlaza() {
        gateway.outcome = () -> { throw new IllegalStateException("timeout"); };

        assertThatThrownBy(this::buy).isInstanceOf(PaymentFailedException.class);
        assertThat(seats.taken).isZero();
    }

    @Test
    @DisplayName("En venta anticipada, sin canjearla no se cobra ni queda entrada")
    void ventaAnticipadaSinCanjear_seRechaza() {
        canBuy = false;
        assertThatThrownBy(this::buy).isInstanceOf(EarlyAccessRequiredException.class);
        assertThat(gateway.charged).isEmpty();
        assertThat(mine()).isEmpty();
    }

    @Test
    @DisplayName("Con entrada para el concierto no se cobra una segunda")
    void segundaCompra_seRechazaSinCobrar() {
        buy();
        assertThatThrownBy(this::buy).isInstanceOf(DuplicateTicketException.class);
        assertThat(gateway.charged).hasSize(1);
        assertThat(seats.taken).isEqualTo(1);
    }

    @Test
    @DisplayName("A los 15 minutos sin pagar se cancela y se libera la plaza, una sola vez")
    void pendienteCaducada_liberaLaPlazaUnaVez() {
        reservations.reserve(user, event);
        Instant now = Instant.now();

        assertThat(expire.execute(now.plus(Duration.ofMinutes(14)))).isZero();
        assertThat(seats.taken).isEqualTo(1);

        Instant late = now.plus(Duration.ofMinutes(16));
        assertThat(expire.execute(late)).isEqualTo(1);
        assertThat(expire.execute(late)).isZero();
        assertThat(seats.taken).isZero();
    }

    @Test
    @DisplayName("Una entrada pagada no caduca")
    void pagada_noCaduca() {
        buy();
        assertThat(expire.execute(Instant.now().plus(Duration.ofDays(1)))).isZero();
        assertThat(seats.taken).isEqualTo(1);
    }

    private static final class FakeSeats implements EventTicketingApi {
        private int taken;

        @Override
        public ReservedSeatView reserveSeat(UUID eventId) {
            taken++;
            return new ReservedSeatView(new BigDecimal("15.50"), "EUR");
        }

        @Override
        public void releaseSeat(UUID eventId) {
            taken--;
        }

        @Override
        public void requireDoorsOpen(UUID eventId) {
            throw new UnsupportedOperationException("La compra no lo usa");
        }

        @Override
        public boolean isOwnedBy(UUID eventId, UUID promoterId) {
            throw new UnsupportedOperationException("La compra no lo usa");
        }
    }

    private static final class FakeGateway implements PaymentGateway {
        private final List<TicketId> charged = new ArrayList<>();
        private Supplier<PaymentResult> outcome = () -> new PaymentResult(true, "tx");

        @Override
        public PaymentResult charge(TicketId ticketId, BigDecimal amount, String currency) {
            PaymentResult result = outcome.get();
            charged.add(ticketId);
            return result;
        }

        @Override
        public PaymentMode mode() {
            return PaymentMode.SIMULATED;
        }
    }
}
