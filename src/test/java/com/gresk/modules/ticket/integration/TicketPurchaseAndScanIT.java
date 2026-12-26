package com.gresk.modules.ticket.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.application.port.in.FinishPastEventsUseCase;
import com.gresk.modules.passport.application.usecase.RegisterCheckInService;
import com.gresk.modules.passport.infrastructure.event.PassportModuleEventListener;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import com.gresk.modules.ticket.application.port.in.ExpirePendingTicketsUseCase;
import com.gresk.modules.ticket.application.usecase.TicketReservationService;
import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.Concurrently;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** De la compra a la puerta contra PostgreSQL: reserva, cobro, QR, escaneo, concurrencia y expiración. */
class TicketPurchaseAndScanIT extends AbstractIntegrationTest {

    private static final UUID OWNER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private TicketReservationService reservations;
    @Autowired private ExpirePendingTicketsUseCase expirePendingTickets;
    @Autowired private TicketApi tickets;
    @Autowired private EventListingApi listings;
    @Autowired private FinishPastEventsUseCase finishPastEvents;
    @Autowired private PassportModuleEventListener passportListener;
    @MockitoSpyBean private PaymentGateway paymentGateway;
    @MockitoSpyBean private RegisterCheckInService registerCheckIn;

    @Test
    @DisplayName("Compra, QR, escaneo y sello del pasaporte; el segundo escaneo se rechaza")
    void compraQrYEscaneo() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID user = user();

        JsonNode ticket = json(buy(user, event), 201);
        String id = ticket.get("id").asText();
        assertThat(ticket.get("status").asText()).isEqualTo("PURCHASED");
        assertThat(ticket.get("paymentMode").asText()).isEqualTo("SIMULATED");
        assertThat(ticket.get("qrCode").asText()).isEqualTo(id);
        assertThat(available(event)).isEqualTo(9);
        assertThat(as(user, "USER", get("/api/v1/tickets/" + id + "/qr")).getContentType()).isEqualTo("image/png");

        assertThat(json(scan(OWNER, ticket.get("qrCode").asText()), 200).get("status").asText()).isEqualTo("USED");
        await().atMost(Duration.ofSeconds(10)).until(() -> stamps(id) == 1);

        assertProblem(scan(OWNER, id), 409, "TICKET_ALREADY_USED");
        passportListener.on(new TicketUsedEvent(UUID.fromString(id), user, event));   // evento repetido
        verify(registerCheckIn, timeout(10_000).times(2)).execute(any());
        assertThat(stamps(id)).isEqualTo(1);
    }

    @Test
    @DisplayName("50 compras a la vez con aforo 10: exactamente 10 entradas y ninguna plaza libre")
    void cincuentaComprasSimultaneas_noSobrevenden() throws Exception {
        UUID event = event("PUBLISHED", 10);
        List<UUID> users = IntStream.range(0, 50).mapToObj(i -> user()).toList();

        List<MockHttpServletResponse> responses = Concurrently.run(users.stream()
                .<Callable<MockHttpServletResponse>>map(user -> () -> buy(user, event)).toList());

        assertThat(responses).filteredOn(r -> r.getStatus() == 201).hasSize(10);
        for (MockHttpServletResponse rejected : responses.stream().filter(r -> r.getStatus() != 201).toList()) {
            assertProblem(rejected, 409, "TICKETS_SOLD_OUT");
        }
        assertThat(tickets(event, "PURCHASED")).isEqualTo(10);
        assertThat(tickets(event, "PENDING_PAYMENT")).isZero();
        assertThat(available(event)).isZero();
    }

    @Test
    @DisplayName("La misma persona comprando a la vez se queda con una sola entrada y ocupa una plaza")
    void comprasSimultaneasDeLaMismaPersona_soloUna() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID user = user();

        List<MockHttpServletResponse> responses = Concurrently.run(IntStream.range(0, 8)
                .<Callable<MockHttpServletResponse>>mapToObj(i -> () -> buy(user, event)).toList());

        assertThat(responses).filteredOn(r -> r.getStatus() == 201).hasSize(1);
        for (MockHttpServletResponse rejected : responses.stream().filter(r -> r.getStatus() != 201).toList()) {
            assertProblem(rejected, 409, "TICKET_ALREADY_PURCHASED");
        }
        assertThat(available(event)).isEqualTo(9);
    }

    @Test
    @DisplayName("Un borrador no está a la venta")
    void compraDeUnBorrador_409() throws Exception {
        UUID event = event("DRAFT", 10);
        assertProblem(buy(user(), event), 409, "EVENT_NOT_ON_SALE");
        assertThat(available(event)).isEqualTo(10);
    }

    @Test
    @DisplayName("Si el pago falla se libera la plaza y se puede volver a comprar")
    void pagoFallido_liberaLaPlaza() throws Exception {
        UUID event = event("PUBLISHED", 1);
        UUID user = user();
        doReturn(new PaymentResult(false, null)).doCallRealMethod().when(paymentGateway).charge(any(), any(), any());

        assertProblem(buy(user, event), 402, "PAYMENT_FAILED");
        assertThat(available(event)).isEqualTo(1);
        assertThat(tickets(event, "CANCELLED")).isEqualTo(1);

        assertThat(buy(user, event).getStatus()).isEqualTo(201);
        assertThat(available(event)).isZero();
    }

    @Test
    @DisplayName("La entrada de otra promotora responde como si no existiera")
    void escaneoDeOtraPromotora_404() throws Exception {
        String id = json(buy(user(), event("PUBLISHED", 10)), 201).get("id").asText();

        assertProblem(scan(OTHER_PROMOTER, id), 404, "TICKET_NOT_FOUND");
        assertProblem(scan(OTHER_PROMOTER, UUID.randomUUID().toString()), 404, "TICKET_NOT_FOUND");
        assertThat(status(id)).isEqualTo("PURCHASED");
    }

    @Test
    @DisplayName("Las entradas canceladas y las pendientes de pago no pasan")
    void escaneoDeCanceladaOPendiente_409() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID pending = reservations.reserve(user(), event).id().value();
        assertProblem(scan(OWNER, pending.toString()), 409, "TICKET_PENDING_PAYMENT");

        String cancelled = json(buy(user(), event), 201).get("id").asText();
        jdbc.update("UPDATE tickets SET status = 'CANCELLED' WHERE id = ?::uuid", cancelled);
        assertProblem(scan(OWNER, cancelled), 409, "TICKET_CANCELLED");
    }

    @Test
    @DisplayName("En la puerta se valida desde 6 horas antes hasta 8 después")
    void escaneoFueraDeHora_409() throws Exception {
        UUID event = event("PUBLISHED", 10);
        String id = json(buy(user(), event), 201).get("id").asText();

        for (String date : List.of("now() + interval '7 hours'", "now() - interval '9 hours'")) {
            jdbc.update("UPDATE events SET event_date = " + date + " WHERE id = ?", event);
            assertProblem(scan(OWNER, id), 409, "EVENT_DOORS_CLOSED");
        }
        assertThat(status(id)).isEqualTo("PURCHASED");
        jdbc.update("UPDATE events SET event_date = now() - interval '7 hours' WHERE id = ?", event);
        assertThat(scan(OWNER, id).getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("Al cancelar el concierto sus entradas dejan de valer y las pagadas quedan por devolver")
    void conciertoCancelado() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID fan = user();
        String paid = json(buy(fan, event), 201).get("id").asText();
        UUID pending = reservations.reserve(user(), event).id().value();

        listings.cancel(event, OWNER);
        listings.cancel(event, OWNER);

        await().atMost(Duration.ofSeconds(10)).until(() -> tickets(event, "CANCELLED") == 2);
        assertThat(eventStatus(event)).isEqualTo("CANCELLED");
        assertThat(count("SELECT count(*) FROM tickets WHERE event_id = ? AND refund_due_at IS NOT NULL", event)).isEqualTo(1);
        assertThat(status(pending.toString())).isEqualTo("CANCELLED");
        assertProblem(scan(OWNER, paid), 409, "TICKET_CANCELLED");
        assertProblem(buy(user(), event), 409, "EVENT_NOT_ON_SALE");
        JsonNode mine = json(as(fan, "USER", get("/api/v1/users/me/tickets")), 200);
        assertThat(mine.findValue("refundPending").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("Con el acceso anticipado activo solo compra quien lo ha canjeado")
    void ventaAnticipada() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID fan = user();
        jdbc.update("INSERT INTO early_access_configs (event_id, enabled, min_level, quota) VALUES (?, true, 'BRONZE', 5)", event);

        assertProblem(buy(fan, event), 403, "EARLY_ACCESS_REQUIRED");
        assertThat(available(event)).isEqualTo(10);

        assertThat(as(fan, "USER", post("/api/v1/events/" + event + "/early-access/redeem")).getStatus()).isEqualTo(204);
        assertThat(buy(fan, event).getStatus()).isEqualTo(201);

        jdbc.update("UPDATE early_access_configs SET enabled = false WHERE event_id = ?", event);
        assertThat(buy(user(), event).getStatus()).isEqualTo(201);
    }

    @Test
    @DisplayName("El job da por terminados los conciertos a las 8 horas de empezar")
    void conciertosPasados_seTerminan() {
        UUID over = event("PUBLISHED", 10);
        UUID running = event("PUBLISHED", 10);
        jdbc.update("UPDATE events SET event_date = now() - interval '9 hours' WHERE id = ?", over);
        jdbc.update("UPDATE events SET event_date = now() - interval '7 hours' WHERE id = ?", running);

        finishPastEvents.execute();

        assertThat(eventStatus(over)).isEqualTo("FINISHED");
        assertThat(eventStatus(running)).isEqualTo("PUBLISHED");
    }

    @Test
    @DisplayName("Dos lectores a la vez: la entrada pasa una vez")
    void escaneosSimultaneos_soloUnoPasa() throws Exception {
        String id = json(buy(user(), event("PUBLISHED", 10)), 201).get("id").asText();

        List<MockHttpServletResponse> responses = Concurrently.run(IntStream.range(0, 5)
                .<Callable<MockHttpServletResponse>>mapToObj(i -> () -> scan(OWNER, id)).toList());

        assertThat(responses).filteredOn(r -> r.getStatus() == 200).hasSize(1);
        assertThat(responses).filteredOn(r -> r.getStatus() == 409).hasSize(4);
    }

    @Test
    @DisplayName("Un fallo en el pasaporte no deshace el escaneo")
    void falloEnElPasaporte_noDeshaceElEscaneo() throws Exception {
        doThrow(new IllegalStateException("pasaporte caído")).when(registerCheckIn).execute(any());
        String id = json(buy(user(), event("PUBLISHED", 10)), 201).get("id").asText();

        assertThat(scan(OWNER, id).getStatus()).isEqualTo(200);
        verify(registerCheckIn, timeout(10_000)).execute(any());
        assertThat(status(id)).isEqualTo("USED");
        assertThat(stamps(id)).isZero();
    }

    @Test
    @DisplayName("Lo vendido, quién entró y mis entradas, leídos de la base de datos")
    void consultas() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID empty = event("PUBLISHED", 10);
        UUID attendee = user();
        String used = json(buy(attendee, event), 201).get("id").asText();
        scan(OWNER, used);
        String imported = json(buy(user(), event), 201).get("id").asText();
        jdbc.update("UPDATE tickets SET price_paid = NULL WHERE id = ?::uuid", imported);
        jdbc.update("UPDATE tickets SET status = 'CANCELLED' WHERE id = ?::uuid", json(buy(attendee, empty), 201).get("id").asText());

        assertThat(tickets.getSales(List.of(event, empty)).get(event))
                .isEqualTo(new TicketSalesView(2, new BigDecimal("20.00"), 1, 1));
        assertThat(tickets.getSales(List.of(empty)).get(empty)).isEqualTo(TicketSalesView.NONE);
        assertThat(tickets.findAttendees(event)).containsExactly(attendee);
        assertThat(tickets.findSoldTo(attendee)).extracting(TicketView::eventId).containsExactly(event);
        JsonNode mine = json(as(attendee, "USER", get("/api/v1/users/me/tickets")), 200);
        assertThat(mine.findValuesAsText("status")).containsExactly("CANCELLED", "USED");
        assertThat(mine.get("total").asInt()).isEqualTo(2);
    }

    @Test
    @DisplayName("La compra que viene de una recomendación se le atribuye")
    void compraRecomendada_seAtribuye() throws Exception {
        UUID event = event("PUBLISHED", 10);
        UUID recommendation = recommendation(event);

        String id = json(as(user(), "USER", post("/api/v1/tickets").contentType("application/json").content(
                "{\"eventId\":\"" + event + "\",\"recommendationId\":\"" + recommendation + "\"}")), 201)
                .get("id").asText();

        await().atMost(Duration.ofSeconds(10)).until(() -> count(
                "SELECT count(*) FROM recommendation_attributions WHERE ticket_id = ?::uuid AND recommendation_id = ?",
                id, recommendation) == 1);
    }

    @Test
    @DisplayName("Al caducar la reserva se libera la plaza y el evento agotado vuelve a la venta")
    void expiracion_liberaLasPlazas() {
        UUID event = event("PUBLISHED", 1);
        UUID ticket = reservations.reserve(user(), event).id().value();
        assertThat(eventStatus(event)).isEqualTo("SOLD_OUT");

        expirePendingTickets.execute(Instant.now());
        assertThat(status(ticket.toString())).isEqualTo("PENDING_PAYMENT");

        jdbc.update("UPDATE tickets SET purchased_at = now() - interval '16 minutes' WHERE id = ?", ticket);
        expirePendingTickets.execute(Instant.now());
        assertThat(status(ticket.toString())).isEqualTo("CANCELLED");
        assertThat(available(event)).isEqualTo(1);
        assertThat(eventStatus(event)).isEqualTo("PUBLISHED");
    }

    @Test
    @DisplayName("La tabla shedlock deja ejecutar un job a una sola instancia")
    void shedlock_unaSolaInstancia() {
        var provider = new JdbcTemplateLockProvider(jdbc);
        var config = new LockConfiguration(Instant.now(), "test-" + UUID.randomUUID(), Duration.ofMinutes(1), Duration.ZERO);
        assertThat(provider.lock(config)).isPresent();
        assertThat(provider.lock(config)).isEmpty();
    }

    // ── Datos ────────────────────────────────────────────────────────────────

    private UUID event(String status, int capacity) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity)
                VALUES (?, 'Bolo', ?, ?, now() + interval '3 hours', 20, 'EUR', ?, ?)""", id, OWNER, status, capacity, capacity);
        return id;
    }

    private UUID user() {
        UUID id = account();
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Persona', 'Madrid')",
                id, id, id + "@example.com");
        return id;
    }

    private UUID account() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')",
                id, id + "@example.com");
        return id;
    }

    private UUID recommendation(UUID event) {
        UUID tastemaker = UUID.randomUUID();
        UUID recommendation = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO tastemaker_profiles (id, account_id, type, display_name, created_at, updated_at)
                VALUES (?, ?, 'JOURNALIST', 'Prescriptora', now(), now())""", tastemaker, account());
        jdbc.update("""
                INSERT INTO recommendations (id, tastemaker_id, target_type, target_id, status, created_at, published_at, updated_at)
                VALUES (?, ?, 'EVENT', ?, 'PUBLISHED', now(), now(), now())""", recommendation, tastemaker, event);
        return recommendation;
    }

    private int available(UUID event) {
        return count("SELECT available_capacity FROM events WHERE id = ?", event);
    }

    private int tickets(UUID event, String status) {
        return count("SELECT count(*) FROM tickets WHERE event_id = ? AND status = ?", event, status);
    }

    private int stamps(String ticket) {
        return count("SELECT count(*) FROM passport_stamps WHERE ticket_id = ?::uuid", ticket);
    }

    private int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    private String status(String ticket) {
        return jdbc.queryForObject("SELECT status FROM tickets WHERE id = ?::uuid", String.class, ticket);
    }

    private String eventStatus(UUID event) {
        return jdbc.queryForObject("SELECT status FROM events WHERE id = ?", String.class, event);
    }

    // ── Peticiones ───────────────────────────────────────────────────────────

    private MockHttpServletResponse buy(UUID user, UUID event) throws Exception {
        return as(user, "USER", post("/api/v1/tickets").contentType("application/json")
                .content("{\"eventId\":\"" + event + "\"}"));
    }

    private MockHttpServletResponse scan(UUID promoter, String qr) throws Exception {
        return as(promoter, "PROMOTER", post("/api/v1/tickets/" + qr + "/scan"));
    }

    private MockHttpServletResponse as(UUID who, String role, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(authentication(new UsernamePasswordAuthenticationToken(
                who.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role)))))).andReturn().getResponse();
    }

    private JsonNode json(MockHttpServletResponse response, int expected) throws Exception {
        String body = response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(expected);
        return objectMapper.readTree(body);
    }

    private void assertProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        assertThat(json(response, status).get("code").asText()).isEqualTo(code);
    }
}
