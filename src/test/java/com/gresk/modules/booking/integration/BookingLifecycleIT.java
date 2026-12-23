package com.gresk.modules.booking.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.booking.api.BookingApi;
import com.gresk.modules.booking.api.BookingView;
import com.gresk.modules.booking.application.port.in.ExpireBookingHoldsUseCase;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** De la primera opción a la confirmación de una fecha, por HTTP y contra PostgreSQL. */
class BookingLifecycleIT extends CommunityIntegrationTest {

    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String BOOKINGS = "/api/v1/bookings";

    @Autowired private BookingApi bookings;
    @Autowired private ExpireBookingHoldsUseCase expireHolds;
    private static final Instant TOMORROW = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);

    @Test
    @DisplayName("Primera opción, segunda, confirmada, cambio de fecha y cancelada")
    void recorridoCompleto() throws Exception {
        String url = BOOKINGS + "/" + hold(artist("Ruta " + UUID.randomUUID()), "Girona", "2031-05-10T20:00:00Z", false, 201).get("id").asText();

        assertThat(problem(send(patch(url + "/promote"), "{\"targetStatus\":\"HOLD_2\"}"), 422)).isEqualTo("HOLD_EXPIRATION_REQUIRED");
        JsonNode second = expect(send(patch(url + "/promote"),
                "{\"targetStatus\":\"HOLD_2\",\"newHoldExpiresAt\":\"" + TOMORROW.plus(3, ChronoUnit.DAYS) + "\"}"), 200);
        assertThat(second.get("status").asText()).isEqualTo("HOLD_2");
        JsonNode confirmed = expect(send(patch(url + "/promote"), "{\"targetStatus\":\"CONFIRMED\"}"), 200);
        assertThat(confirmed.get("status").asText()).isEqualTo("CONFIRMED");
        assertThat(confirmed.get("holdExpiresAt").isNull()).isTrue();
        assertThat(problem(send(patch(url + "/promote"), "{\"targetStatus\":\"CONFIRMED\"}"), 422)).isEqualTo("INVALID_BOOKING_STATUS_TRANSITION");

        JsonNode sheet = expect(send(put(url + "/day-sheet"), """
                {"showDate":"2031-05-10","entries":[{"time":"20:00","type":"DOORS","label":"Puertas"},
                                                     {"time":"10:30","type":"LOAD_IN","label":"Carga","notes":"Muelle"}]}"""), 200);
        assertThat(sheet.at("/daySheet/entries").findValuesAsText("time")).containsExactly("10:30", "20:00");

        assertThat(bookings.findAll(List.of(UUID.fromString(sheet.get("id").asText())), PROMOTER).getFirst().daySheet())
                .extracting(BookingView.DaySheetLine::label).containsExactly("Carga", "Puertas");

        String payment = milestone(confirmed, "PAYMENT").get("milestoneId").asText();
        String rider = milestone(confirmed, "RIDER_SUBMISSION").get("milestoneId").asText();
        JsonNode paid = expect(send(patch(url + "/milestones/" + payment + "/complete"), "{\"notes\":\"Transferido\"}"), 200);
        assertThat(milestone(paid, "PAYMENT").get("status").asText()).isEqualTo("COMPLETED");
        assertThat(problem(patch(url + "/milestones/" + payment + "/complete"), 422)).isEqualTo("MILESTONE_ALREADY_COMPLETED");
        assertThat(problem(patch(url + "/milestones/" + UUID.randomUUID() + "/skip"), 404)).isEqualTo("MILESTONE_NOT_FOUND");

        JsonNode moved = expect(send(patch(url + "/reschedule"), "{\"newEventDate\":\"2031-06-10T20:00:00Z\"}"), 200);
        assertThat(milestone(moved, "PAYMENT").get("dueDate").asText()).as("lo ya pagado no se mueve").isEqualTo("2031-04-10T20:00:00Z");
        assertThat(milestone(moved, "RIDER_SUBMISSION").get("dueDate").asText()).isEqualTo("2031-05-27T20:00:00Z");
        assertThat(moved.at("/daySheet/showDate").asText()).isEqualTo("2031-06-10");
        assertThat(expect(get(url + "/day-sheet").with(promoter(PROMOTER)), 200).get("entries")).hasSize(2);
        assertThat(milestone(expect(send(patch(url + "/milestones/" + rider + "/skip"), "{\"reason\":\"No hace falta\"}"), 200), "RIDER_SUBMISSION")
                .get("status").asText()).isEqualTo("SKIPPED");

        JsonNode cancelled = expect(send(post(url + "/cancel"), "{\"reason\":\"Sin acuerdo\"}"), 200);
        assertThat(cancelled.get("status").asText()).isEqualTo("CANCELLED");
        assertThat(cancelled.get("notes").asText()).isEqualTo("Primera toma | Sin acuerdo");
        assertThat(problem(send(patch(url + "/reschedule"), "{\"newEventDate\":\"2031-07-10T20:00:00Z\"}"), 422)).isEqualTo("INVALID_BOOKING");
    }

    @Test
    @DisplayName("La exclusividad avisa de otra fecha cercana del mismo artista, y se puede forzar")
    void exclusividad() throws Exception {
        UUID artist = artist("Exclusiva " + UUID.randomUUID());
        String first = hold(artist, "Girona", "2031-05-10T20:00:00Z", false, 201).get("id").asText();
        JsonNode conflict = hold(artist, "girona", "2031-05-15T20:00:00Z", false, 409);
        assertThat(conflict.get("code").asText()).isEqualTo("TERRITORIAL_EXCLUSIVITY_CONFLICT");
        assertThat(conflict.findValuesAsText("conflictingBookingIds")).isNotNull();

        JsonNode check = expect(send(post(BOOKINGS + "/exclusivity/check"), """
                {"artistId":"%s","eventDate":"2031-05-12T20:00:00Z","daysBefore":15,"daysAfter":15,
                 "venue":{"venueName":"Otra","country":"España","city":"Girona"}}""".formatted(artist)), 200);
        assertThat(check.findValuesAsText("conflictingBookingId")).containsExactly(first);

        hold(artist, "Girona", "2031-05-15T20:00:00Z", true, 201);
        hold(artist, "Lugo", "2031-05-15T20:00:00Z", false, 201);
    }

    @Test
    @DisplayName("Listado, gantt por sala y gira del artista, dentro del rango")
    void vistas() throws Exception {
        UUID artist = artist("Gira " + UUID.randomUUID());
        String may = hold(artist, "Girona", "2032-05-10T20:00:00Z", false, 201).get("id").asText();
        String july = hold(artist, "Lugo", "2032-07-10T20:00:00Z", false, 201).get("id").asText();

        JsonNode list = expect(range(BOOKINGS, "2032-05-01", "2032-06-01"), 200);
        assertThat(list.findValuesAsText("id")).contains(may).doesNotContain(july);
        assertThat(expect(range(BOOKINGS, "2032-05-01", "2032-06-01").param("status", "CONFIRMED"), 200).findValuesAsText("id")).doesNotContain(may);
        JsonNode gantt = expect(range(BOOKINGS + "/venues/gantt", "2032-05-01", "2032-08-01"), 200);
        assertThat(gantt.findValuesAsText("bookingId")).contains(may, july);
        assertThat(gantt.findValuesAsText("artistName")).anyMatch(name -> name.startsWith("Gira "));
        JsonNode tour = expect(range(BOOKINGS + "/artists/" + artist + "/timeline", "2032-05-01", "2032-08-01"), 200);
        assertThat(tour.findValuesAsText("bookingId")).containsExactly(may, july);
        assertThat(tour.get(0).get("pendingMilestones").asInt()).isEqualTo(2);
        assertThat(tour.get(0).get("nextMilestoneTitle").asText()).isEqualTo("Depósito");
    }

    @Test
    @DisplayName("Una opción vencida caduca sola; una confirmada, no")
    void caducidad() throws Exception {
        UUID artist = artist("Caduca " + UUID.randomUUID());
        String expired = hold(artist, "Girona", "2033-05-10T20:00:00Z", true, 201).get("id").asText();
        String confirmed = hold(artist, "Girona", "2033-05-11T20:00:00Z", true, 201).get("id").asText();
        expect(send(patch(BOOKINGS + "/" + confirmed + "/promote"), "{\"targetStatus\":\"CONFIRMED\"}"), 200);
        jdbc.update("UPDATE bookings SET hold_expires_at = now() - interval '1 hour' WHERE id IN (?::uuid, ?::uuid)", expired, confirmed);

        expireHolds.execute();

        assertThat(status(expired)).isEqualTo("EXPIRED");
        assertThat(status(confirmed)).isEqualTo("CONFIRMED");
    }

    @Test
    @DisplayName("Si se confirma ocho veces a la vez, solo vale una")
    void cambiosSimultaneos() throws Exception {
        String url = BOOKINGS + "/" + hold(artist("Carrera " + UUID.randomUUID()), "Girona", "2033-06-10T20:00:00Z", true, 201).get("id").asText();
        List<Integer> statuses = Concurrently.run(Stream.generate(() ->
                statusOf(send(patch(url + "/promote"), "{\"targetStatus\":\"CONFIRMED\"}"))).limit(8).toList());
        assertThat(statuses).containsOnlyOnce(200);
        assertThat(statuses).allMatch(status -> List.of(200, 409, 422).contains(status));
    }

    private String status(String id) throws Exception {
        return expect(get(BOOKINGS + "/" + id).with(promoter(PROMOTER)), 200).get("status").asText();
    }

    @Test
    @DisplayName("Una reserva ajena no se ve")
    void ajena() throws Exception {
        String id = hold(artist("Ajena " + UUID.randomUUID()), "Girona", "2031-05-10T20:00:00Z", false, 201).get("id").asText();
        assertThat(expect(get(BOOKINGS + "/" + id).with(promoter(OTHER)), 404).get("code").asText()).isEqualTo("BOOKING_NOT_FOUND");
        assertThat(bookings.findAll(List.of(UUID.fromString(id)), OTHER)).isEmpty();
        assertThat(bookings.findAll(List.of(UUID.fromString(id)), PROMOTER)).extracting(BookingView::venueCity).containsExactly("Girona");
        expect(get(BOOKINGS + "/" + UUID.randomUUID()).with(promoter(PROMOTER)), 404);
    }

    private JsonNode hold(UUID artist, String city, String date, boolean force, int status) throws Exception {
        return expect(send(post(BOOKINGS + "/holds"), """
                {"artistId":"%s","venue":{"venueName":"Sala %s","country":"España","city":"%s"},"eventDate":"%s",
                 "holdLevel":"HOLD_1","holdExpiresAt":"%s","notes":"Primera toma","forceIgnoreConflicts":%s,
                 "milestoneBlueprints":[{"type":"RIDER_SUBMISSION","title":"Rider","offsetDays":-14},
                                        {"type":"PAYMENT","title":"Depósito","offsetDays":-30}],
                 "exclusivity":{"country":"España","city":"%s","daysBefore":15,"daysAfter":15}}"""
                .formatted(artist, city, city, date, TOMORROW, force, city)), status);
    }

    private static JsonNode milestone(JsonNode booking, String type) {
        for (JsonNode milestone : booking.get("milestones")) if (milestone.get("type").asText().equals(type)) return milestone;
        throw new AssertionError("Sin hito " + type);
    }

    private static MockHttpServletRequestBuilder range(String url, String from, String to) {
        return get(url).param("from", from + "T00:00:00Z").param("to", to + "T00:00:00Z").with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request.with(promoter(PROMOTER)), status).get("code").asText();
    }
}
