package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import com.gresk.modules.ticket.application.command.ScanTicketCommand;
import com.gresk.modules.ticket.application.query.GetTicketQrQuery;
import com.gresk.modules.ticket.domain.exception.InvalidTicketStateException;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.infrastructure.adapter.qr.ZXingQrCodeGenerator;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.ConflictException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** QR, escaneo, mis entradas y lo que se cuenta a otros módulos. */
class TicketServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private final UUID user = UUID.randomUUID();
    private final UUID event = UUID.randomUUID();
    private final InMemoryTickets tickets = new InMemoryTickets();
    private final TicketApi api = new TicketApiService(tickets);
    private final EventTicketingApi events = mock(EventTicketingApi.class);
    private final List<Object> published = new ArrayList<>();
    private final ScanTicketService scan = new ScanTicketService(tickets, events, published::add);
    private final GetTicketQrService qr = new GetTicketQrService(tickets, new ZXingQrCodeGenerator());

    private Ticket saved(UUID owner, TicketStatus status, String price) {
        QrCode code = status == TicketStatus.PENDING_PAYMENT ? null : QrCode.of("qr");
        return tickets.save(Ticket.reconstitute(TicketId.generate(), UserId.of(owner), new EventId(event), code, status, Instant.now(),
                null, price != null ? new BigDecimal(price) : null, null));
    }

    @Test
    void escanear_marcaLaEntradaYLoAvisa() {
        when(events.isOwnedBy(event, PROMOTER)).thenReturn(true);
        Ticket ticket = saved(user, TicketStatus.PURCHASED, "10");

        assertThat(scan.execute(new ScanTicketCommand(ticket.getId().value(), PROMOTER)).getStatus()).isEqualTo(TicketStatus.USED);
        assertThat(published).containsExactly(new TicketUsedEvent(ticket.getId().value(), user, event));
    }

    @Test
    void escanearFueraDeHora_seRechaza() {
        when(events.isOwnedBy(event, PROMOTER)).thenReturn(true);
        doThrow(new ConflictException("EVENT_DOORS_CLOSED", "Pronto")).when(events).requireDoorsOpen(event);
        Ticket ticket = saved(user, TicketStatus.PURCHASED, "10");

        assertThatThrownBy(() -> scan.execute(new ScanTicketCommand(ticket.getId().value(), PROMOTER))).isInstanceOf(ConflictException.class);
        assertThat(published).isEmpty();
    }

    @Test
    void siSeCancelaElConcierto_lasPagadasQuedanPorDevolver() {
        Ticket paid = saved(user, TicketStatus.PURCHASED, "10");
        Ticket inside = saved(user, TicketStatus.USED, "10");
        Ticket imported = saved(user, TicketStatus.PURCHASED, null);
        Ticket free = saved(user, TicketStatus.PURCHASED, "0");
        Ticket pending = saved(user, TicketStatus.PENDING_PAYMENT, "10");
        Ticket before = saved(user, TicketStatus.CANCELLED, "10");
        CancelEventTicketsService cancel = new CancelEventTicketsService(tickets);

        cancel.execute(event);
        Instant due = paid.getRefundDueAt();
        cancel.execute(event);

        assertThat(List.of(paid, inside, imported, free, pending, before)).extracting(Ticket::getStatus).containsOnly(TicketStatus.CANCELLED);
        assertThat(List.of(paid, inside, imported)).extracting(Ticket::getRefundDueAt).containsOnly(due).doesNotContainNull();
        assertThat(List.of(free, pending, before)).extracting(Ticket::getRefundDueAt).containsOnlyNulls();
    }

    @Test
    void escanearLaDeOtraPromotora_esComoSiNoExistiera() {
        Ticket ticket = saved(user, TicketStatus.PURCHASED, "10");

        assertThatThrownBy(() -> scan.execute(new ScanTicketCommand(ticket.getId().value(), PROMOTER))).isInstanceOf(TicketNotFoundException.class);
        assertThatThrownBy(() -> scan.execute(new ScanTicketCommand(UUID.randomUUID(), PROMOTER))).isInstanceOf(TicketNotFoundException.class);
        assertThat(published).isEmpty();
    }

    @Test
    void elQrSoloLoVeSuDuenoYSiEstaPagada() {
        Ticket paid = saved(user, TicketStatus.PURCHASED, "10");
        Ticket pending = saved(user, TicketStatus.PENDING_PAYMENT, "10");

        assertThat(qr.execute(new GetTicketQrQuery(paid.getId().value(), user))).startsWith(0x89, 'P', 'N', 'G');
        assertThatThrownBy(() -> qr.execute(new GetTicketQrQuery(paid.getId().value(), UUID.randomUUID())))
                .isInstanceOf(TicketNotFoundException.class);
        assertThatThrownBy(() -> qr.execute(new GetTicketQrQuery(pending.getId().value(), user)))
                .isInstanceOf(InvalidTicketStateException.class);
    }

    @Test
    void misEntradas_incluyenLasPendientesYLasCanceladas() {
        for (TicketStatus status : TicketStatus.values()) saved(user, status, "10");
        saved(UUID.randomUUID(), TicketStatus.PURCHASED, "10");

        var page = new GetUserTicketsService(tickets).execute(user, PageQuery.of(0, 3));
        assertThat(page.content()).hasSize(3);
        assertThat(page.total()).isEqualTo(TicketStatus.values().length);
    }

    @Test
    void paraOtrosModulosSoloCuentanLasVendidas() {
        UUID attendee = UUID.randomUUID();
        Ticket purchased = saved(user, TicketStatus.PURCHASED, "10");
        Ticket used = saved(attendee, TicketStatus.USED, "7.50");
        saved(user, TicketStatus.USED, null);
        Ticket cancelled = saved(user, TicketStatus.CANCELLED, "10");
        Ticket pending = saved(user, TicketStatus.PENDING_PAYMENT, "10");

        assertThat(api.findSold(purchased.getId().value())).get().extracting(TicketView::used).isEqualTo(false);
        assertThat(api.findSold(used.getId().value())).get().extracting(TicketView::used).isEqualTo(true);
        assertThat(api.findSold(cancelled.getId().value())).isEmpty();
        assertThat(api.findSold(pending.getId().value())).isEmpty();
        assertThat(api.findSoldTo(user)).hasSize(2);
        assertThat(api.findAttendees(event)).containsExactlyInAnyOrder(attendee, user);
    }

    @Test
    void laRecaudacionUsaLoPagado_yElPrecioDelEventoSoloSiFalta() {
        saved(user, TicketStatus.PURCHASED, "10");
        saved(user, TicketStatus.USED, "7.50");
        saved(user, TicketStatus.USED, null);
        UUID empty = UUID.randomUUID();

        Map<UUID, TicketSalesView> sales = api.getSales(List.of(event, empty));
        assertThat(sales.get(event).sold()).isEqualTo(3);
        assertThat(sales.get(event).gross(new BigDecimal("20"))).isEqualByComparingTo("37.50");
        assertThat(sales.get(event).gross(null)).isEqualByComparingTo("17.50");
        assertThat(sales.get(empty)).isEqualTo(TicketSalesView.NONE);
        assertThat(api.getSales(List.of())).isEmpty();
    }
}
