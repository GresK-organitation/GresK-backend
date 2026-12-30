package com.gresk.modules.overview.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Lo que ve el panel, con PostgreSQL. Los datos se siembran en SQL: no depende de cómo esté hecho cada módulo por dentro. */
class OverviewIT extends CommunityIntegrationTest {

    private static final Instant DATE = Instant.parse("2036-05-10T20:00:00Z");

    private UUID owner;
    private UUID event;
    private UUID show;

    @BeforeEach
    void seed() {
        owner = newPromoter();
        UUID headliner = artist("Capital Boys");
        event = event(headliner, DATE, 41.0, 2.0);
        jdbc.update("INSERT INTO event_artists (event_id, artist_id, position) VALUES (?, ?, 1)", event, artist("Teloneros"));
        show = show("Trap Capital Live", "CONFIRMADO", "Sala Lejana", event);
    }

    @Test
    void elExpedienteReuneTodoLoDeLaProduccionYLoQueLeFalta() throws Exception {
        UUID signed = contract("GRK-1", "SIGNED", show, null, "LINKED");
        UUID byEvent = contract("GRK-2", "DRAFT", null, event, "LINKED");
        contract("GRK-3", "DRAFT", null, null, "UNASSIGNED");
        installment(signed, "2036-05-02", 500);
        installment(byEvent, "2036-05-01", 250.5);
        email("Horarios", show, null, "LINKED", 60);
        email("Rider", null, event, "LINKED", 0);
        email("Otra cosa", null, null, "UNASSIGNED", 0);
        rider(event);
        task("Llamar a la sala", event, false);
        task("Hecha", event, true);

        JsonNode overview = read("/shows/" + show + "/overview");

        assertThat(overview.at("/show/name").asText()).isEqualTo("Trap Capital Live");
        assertThat(overview.at("/show/status").asText()).isEqualTo("CONFIRMADO");
        assertThat(overview.at("/show/scheduledDate").asText()).isEqualTo("2036-05-10T20:00:00Z");
        assertThat(overview.at("/show/venueName").asText()).isEqualTo("Sala Lejana");
        assertThat(overview.at("/show/confirmedCapacity").asInt()).isEqualTo(300);
        assertThat(overview.at("/show/venueId").isNull()).isTrue();
        assertThat(overview.at("/show/linkedEventId").asText()).isEqualTo(event.toString());
        assertThat(overview.get("contracts")).extracting(c -> c.get("referenceNumber").asText()).containsExactly("GRK-2", "GRK-1");
        assertThat(overview.at("/contracts/1/status").asText()).isEqualTo("SIGNED");
        assertThat(overview.at("/contracts/1/type").asText()).isEqualTo("PERFORMANCE");
        assertThat(overview.at("/contracts/1/partyBName").asText()).isEqualTo("Capital Boys SL");
        assertThat(overview.at("/contracts/1/feeAmount").asDouble()).isEqualTo(1800);
        assertThat(overview.at("/contracts/1/feeCurrency").asText()).isEqualTo("EUR");
        assertThat(overview.get("emails")).extracting(e -> e.get("subject").asText()).containsExactly("Rider", "Horarios");
        assertThat(overview.at("/emails/0/fromAddress").asText()).isEqualTo("sala@example.com");
        assertThat(overview.at("/emails/0/fromName").asText()).isEqualTo("Sala Apolo");
        assertThat(overview.at("/emails/0/classification").asText()).isEqualTo("HORARIO");
        assertThat(overview.at("/emails/0/processingStatus").asText()).isEqualTo("DONE");
        assertThat(overview.get("installments")).extracting(i -> i.get("dueDate").asText()).containsExactly("2036-05-01", "2036-05-02");
        assertThat(overview.at("/installments/0/contractId").asText()).isEqualTo(byEvent.toString());
        assertThat(overview.at("/installments/0/amount").asDouble()).isEqualTo(250.5);
        assertThat(overview.at("/installments/0/purpose").asText()).isEqualTo("DEPOSIT");
        assertThat(overview.at("/installments/0/status").asText()).isEqualTo("PENDING");
        assertThat(overview.at("/rider/requiredTotal").asInt()).isEqualTo(2);
        assertThat(overview.at("/rider/requiredUnconfirmed").asInt()).isEqualTo(1);
        assertThat(overview.get("tasks")).extracting(t -> t.get("title").asText()).containsExactly("Llamar a la sala");
        assertThat(overview.get("artists")).extracting(JsonNode::asText).containsExactly("Capital Boys", "Teloneros");
        assertThat(overview.at("/readiness/nextStatus").asText()).isEqualTo("EN_VENTA");
        assertThat(overview.at("/readiness/requirements")).extracting(r -> r.get("key").asText() + " " + r.get("done").asBoolean())
                .containsExactly("venue true", "listing true", "signedContract true", "rider true");
    }

    @Test
    void unaProduccionRecienEmpezadaNoTieneNadaYLaDeOtraNoExiste() throws Exception {
        UUID empty = show("Idea", "BORRADOR", null, null);

        JsonNode overview = read("/shows/" + empty + "/overview");
        assertThat(overview.get("contracts")).isEmpty();
        assertThat(overview.get("artists")).isEmpty();
        assertThat(overview.get("rider").isNull()).isTrue();
        assertThat(overview.at("/readiness/requirements")).extracting(r -> r.get("done").asBoolean()).contains(false);

        JsonNode problem = expect(get("/api/v1/shows/" + show + "/overview").with(promoter(newPromoter())), 404);
        assertThat(problem.get("code").asText()).isEqualTo("SHOW_NOT_FOUND");
        expect(get("/api/v1/shows/" + show + "/overview").with(fan(UUID.randomUUID())), 403);
    }

    @Test
    void laColaTraeLoQueNoTieneProduccionYCuantoHay() throws Exception {
        contract("GRK-1", "DRAFT", null, null, "UNASSIGNED");
        contract("GRK-2", "DRAFT", null, null, "GENERAL");
        email("Antiguo", null, null, "UNASSIGNED", 60);
        email("Reciente", null, null, "UNASSIGNED", 0);
        email("Asignado", show, null, "LINKED", 0);

        JsonNode queue = read("/unassigned");

        assertThat(queue.get("emails")).extracting(e -> e.get("subject").asText()).containsExactly("Reciente", "Antiguo");
        assertThat(queue.get("contracts")).extracting(c -> c.get("referenceNumber").asText()).containsExactly("GRK-1");
        assertThat(queue.get("emailCount").asInt()).isEqualTo(2);
        assertThat(queue.get("contractCount").asInt()).isEqualTo(1);
    }

    @Test
    void laBusquedaMiraEnTodoLoDeLaPromotoraYNoTrataLosComodinesComoTales() throws Exception {
        contract("GRK-CAPITAL", "DRAFT", null, null, "UNASSIGNED");
        email("Oferta capital 100%", null, null, "UNASSIGNED", 0);
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, 'Capital Sound', 'Girona', 'a@test.com')", UUID.randomUUID(), owner);

        JsonNode hits = read("/search?q=capital");
        assertThat(hits.at("/shows/0/title").asText()).isEqualTo("Trap Capital Live");
        assertThat(hits.at("/shows/0/detail").asText()).isEqualTo("Sala Lejana");
        assertThat(hits.at("/shows/0/id").asText()).isEqualTo(show.toString());
        // Solo los suyos: «Capital Boys» es de otra promotora
        assertThat(hits.get("artists")).extracting(a -> a.get("title").asText() + " " + a.get("detail").asText()).containsExactly("Capital Sound Girona");
        assertThat(hits.at("/contracts/0/title").asText()).isEqualTo("GRK-CAPITAL");
        assertThat(hits.at("/contracts/0/detail").asText()).isEqualTo("Capital Boys SL");
        assertThat(hits.at("/emails/0/detail").asText()).isEqualTo("Sala Apolo");

        assertThat(read("/search?q=LEJANA").get("shows")).hasSize(1);
        assertThat(read("/search?q=0%").get("emails")).hasSize(1);
        assertThat(read("/search?q=_a").get("shows")).isEmpty();
        assertThat(read("/search?q=c").get("shows")).isEmpty();
    }

    @Test
    void unCorreoSugiereLaProduccionQueMenciona() throws Exception {
        show("Cancelado Capital Boys", "CANCELADO", null, event);
        UUID email = email("Horarios de Trap Capital Live con Capital Boys", null, null, "UNASSIGNED", 0);

        JsonNode suggestions = read("/promoters/me/emails/" + email + "/suggested-shows");

        assertThat(suggestions).hasSize(1);
        assertThat(suggestions.at("/0/showId").asText()).isEqualTo(show.toString());
        assertThat(suggestions.at("/0/confidence").asText()).isEqualTo("ALTA");
        assertThat(suggestions.at("/0/score").asInt()).isEqualTo(85);
        assertThat(suggestions.at("/0/reasons")).hasSize(2);
        JsonNode problem = expect(get("/api/v1/promoters/me/emails/" + email + "/suggested-shows").with(promoter(newPromoter())), 404);
        assertThat(problem.get("code").asText()).isEqualTo("EMAIL_MESSAGE_NOT_FOUND");
    }

    private JsonNode read(String path) throws Exception {
        int query = path.indexOf("?q=");
        MockHttpServletRequestBuilder request = query < 0 ? get("/api/v1" + path)
                : get("/api/v1" + path.substring(0, query)).param("q", path.substring(query + 3));
        return expect(request.with(promoter(owner)), 200);
    }

    private UUID show(String name, String status, String venue, UUID linkedEvent) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO shows (id, promoter_id, name, status, scheduled_date, venue_name, confirmed_capacity, linked_marketplace_event_id)
                VALUES (?, ?, ?, ?, ?, ?, 300, ?)""", id, owner, name, status, Timestamp.from(DATE), venue, linkedEvent);
        return id;
    }

    /** El último que se crea es el último que se ha tocado. */
    private UUID contract(String number, String status, UUID linkedShow, UUID linkedEvent, String linkStatus) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO contracts (id, promoter_id, type, reference_number, status, party_a_name, party_b_name, fee_amount, fee_currency,
                                       show_id, linked_event_id, link_status, created_at, updated_at)
                VALUES (?, ?, 'PERFORMANCE', ?, ?, 'Promotora', 'Capital Boys SL', 1800, 'EUR', ?, ?, ?, clock_timestamp(), clock_timestamp())""",
                id, owner, number, status, linkedShow, linkedEvent, linkStatus);
        return id;
    }

    private void installment(UUID contract, String dueDate, double amount) {
        jdbc.update("""
                INSERT INTO payment_installments (id, promoter_id, purpose, linked_contract_id, amount, currency, due_date, status)
                VALUES (?, ?, 'DEPOSIT', ?, ?, 'EUR', ?::date, 'PENDING')""", UUID.randomUUID(), owner, contract, amount, dueDate);
    }

    private UUID email(String subject, UUID linkedShow, UUID linkedEvent, String linkStatus, int minutesAgo) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO email_messages (id, promoter_id, message_id_external, thread_id_external, from_address, from_name, subject, body_text,
                                            classification, processing_status, show_id, event_id, link_status, received_at, created_at)
                VALUES (?, ?, ?, ?, 'sala@example.com', 'Sala Apolo', ?, 'Hola', 'HORARIO', 'DONE', ?, ?, ?, ?, now())""",
                id, owner, id.toString(), id.toString(), subject, linkedShow, linkedEvent, linkStatus,
                Timestamp.from(Instant.now().minusSeconds(60L * minutesAgo)));
        return id;
    }

    /** Dos cosas imprescindibles, una sin confirmar, y otra que no lo es. */
    private void rider(UUID ofEvent) {
        UUID rider = UUID.randomUUID();
        UUID checklist = UUID.randomUUID();
        jdbc.update("INSERT INTO technical_riders (id, artist_id, promoter_id, name) VALUES (?, ?, ?, 'Rider')", rider, artist("Con rider"), owner);
        jdbc.update("INSERT INTO event_rider_checklists (id, event_id, rider_id) VALUES (?, ?, ?)", checklist, ofEvent, rider);
        String entry = "INSERT INTO checklist_entries (entry_id, checklist_id, category, description, required, confirmed) VALUES (?, ?, 'SOUND_PA', 'PA', ?, ?)";
        jdbc.update(entry, UUID.randomUUID(), checklist, true, true);
        jdbc.update(entry, UUID.randomUUID(), checklist, true, false);
        jdbc.update(entry, UUID.randomUUID(), checklist, false, false);
    }

    private void task(String title, UUID ofEvent, boolean completed) {
        jdbc.update("""
                INSERT INTO agenda_entries (id, promoter_id, type, title, start_at, linked_entity_type, linked_entity_id, completed, created_at, updated_at)
                VALUES (?, ?, 'TASK', ?, ?, 'EVENT', ?, ?, now(), now())""", UUID.randomUUID(), owner, title, Timestamp.from(DATE), ofEvent, completed);
    }
}
