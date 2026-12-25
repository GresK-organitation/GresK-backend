package com.gresk.modules.agenda.integration;

import com.gresk.modules.agenda.application.port.in.SendRemindersUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.gresk.support.ExternalServices;
import java.util.Arrays;
import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Tareas, citas y series que se repiten, por HTTP y contra PostgreSQL. */
class AgendaEntriesIT extends CommunityIntegrationTest {

    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String ENTRIES = "/api/v1/agenda/entries";

    @Autowired private SendRemindersUseCase sendReminders;

    @Test
    @DisplayName("Una tarea se crea, se edita, se completa y se borra")
    void tarea() throws Exception {
        String url = ENTRIES + "/" + create("""
                {"type":"TASK","title":"Llamar a la sala","startAt":"2033-01-10T10:00:00Z","label":"Producción"}""");
        JsonNode edited = expect(send(put(url), "{\"title\":\"Llamar al técnico\",\"startAt\":\"2033-01-11T10:00:00Z\"}"), 200);
        assertThat(edited.get("title").asText()).isEqualTo("Llamar al técnico");
        assertThat(edited.get("label").isNull()).as("editar sustituye todos los campos").isTrue();
        assertThat(expect(patch(url + "/complete").with(promoter(PROMOTER)), 200).get("completed").asBoolean()).isTrue();
        assertThat(expect(patch(url + "/complete").with(promoter(PROMOTER)), 422).get("code").asText()).isEqualTo("INVALID_AGENDA_ENTRY");

        expect(get(url).with(promoter(OTHER)), 404);
        expect(delete(url).with(promoter(PROMOTER)), 204);
        assertThat(expect(get(url).with(promoter(PROMOTER)), 404).get("code").asText()).isEqualTo("AGENDA_ENTRY_NOT_FOUND");
    }

    @Test
    @DisplayName("Una serie semanal admite cambiar un día, borrar otro y cortar desde una fecha")
    void serie() throws Exception {
        String url = ENTRIES + "/" + create("""
                {"type":"APPOINTMENT","title":"Reunión","startAt":"2033-02-01T10:00:00Z","endAt":"2033-02-01T11:00:00Z",
                 "recurrenceFrequency":"WEEKLY","recurrenceByDay":["TUESDAY"]}""");
        assertThat(starts("2033-02-01", "2033-02-28", "APPOINTMENT")).containsExactly(
                "2033-02-01T10:00:00Z", "2033-02-08T10:00:00Z", "2033-02-15T10:00:00Z", "2033-02-22T10:00:00Z");

        expect(send(put(url).param("scope", "THIS_ONLY").param("occurrenceDate", "2033-02-08T10:00:00Z"),
                "{\"title\":\"Reunión movida\",\"startAt\":\"2033-02-09T12:00:00Z\"}"), 200);
        expect(delete(url).param("scope", "THIS_ONLY").param("occurrenceDate", "2033-02-15T10:00:00Z").with(promoter(PROMOTER)), 204);
        assertThat(starts("2033-02-01", "2033-02-28", "APPOINTMENT")).containsExactly(
                "2033-02-01T10:00:00Z", "2033-02-09T12:00:00Z", "2033-02-22T10:00:00Z");

        expect(delete(url).param("scope", "THIS_AND_FOLLOWING").param("occurrenceDate", "2033-02-22T10:00:00Z").with(promoter(PROMOTER)), 204);
        assertThat(starts("2033-02-01", "2033-03-31", "APPOINTMENT")).hasSize(2);
        assertThat(expect(delete(url).param("scope", "THIS_ONLY").with(promoter(PROMOTER)), 400).get("code").asText())
                .isEqualTo("OCCURRENCE_DATE_REQUIRED");
        expect(delete(url).with(promoter(PROMOTER)), 204);
        assertThat(starts("2033-02-01", "2033-03-31", "APPOINTMENT")).as("la serie se lleva sus excepciones").isEmpty();
    }

    @Test
    @DisplayName("Cambiar desde una fecha parte la serie en dos")
    void desdeUnaFecha() throws Exception {
        String url = ENTRIES + "/" + create("""
                {"type":"REMINDER","title":"Factura","startAt":"2033-04-01T09:00:00Z","recurrenceFrequency":"DAILY","recurrenceCount":4}""");
        expect(send(put(url).param("scope", "THIS_AND_FOLLOWING").param("occurrenceDate", "2033-04-03T09:00:00Z"),
                "{\"title\":\"Factura nueva\",\"startAt\":\"2033-04-03T15:00:00Z\"}"), 200);
        assertThat(starts("2033-04-01", "2033-04-30", "REMINDER")).containsExactly(
                "2033-04-01T09:00:00Z", "2033-04-02T09:00:00Z", "2033-04-03T15:00:00Z", "2033-04-04T15:00:00Z");
    }

    @Test
    @DisplayName("La vista junta la agenda con los conciertos de la promotora")
    void vista() throws Exception {
        UUID concert = event(artist("Agenda " + UUID.randomUUID()), Instant.parse("2033-06-01T20:00:00Z"), 41.98, 2.82);
        String day = "2033-06-01";
        assertThat(view(day, day, "GRESK_EVENT").findValuesAsText("id")).contains(concert.toString());
        assertThat(view(day, day, "TASK").findValuesAsText("id")).doesNotContain(concert.toString());
    }

    @Test
    @DisplayName("Sin título, o una cita que acaba antes de empezar, no entra")
    void validacion() throws Exception {
        expect(send(post(ENTRIES), "{\"type\":\"TASK\",\"title\":\" \"}"), 400);
        expect(send(post(ENTRIES), "{\"type\":\"APPOINTMENT\",\"title\":\"Sin hora\"}"), 422);
        expect(send(post(ENTRIES), """
                {"type":"APPOINTMENT","title":"Al revés","startAt":"2033-01-10T10:00:00Z","endAt":"2033-01-10T09:00:00Z"}"""), 422);
    }

    @Test
    @DisplayName("Cambiar dos veces el mismo día deja solo el último cambio")
    void mismoDiaDosVeces() throws Exception {
        String url = ENTRIES + "/" + create("""
                {"type":"TASK","title":"Diaria","startAt":"2033-08-01T09:00:00Z","recurrenceFrequency":"WEEKLY","recurrenceCount":7,
                 "recurrenceByDay":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"]}""");
        for (String title : List.of("Primero", "Segundo")) {
            expect(send(put(url).param("scope", "THIS_ONLY").param("occurrenceDate", "2033-08-03T09:00:00Z"),
                    "{\"title\":\"" + title + "\",\"startAt\":\"2033-08-03T12:00:00Z\"}"), 200);
        }
        assertThat(view("2033-08-01", "2033-08-31", "TASK").findValuesAsText("title")).hasSize(7).contains("Segundo").doesNotContain("Primero");
    }

    @Test
    @DisplayName("Un recordatorio llega por correo una sola vez")
    void recordatorio() throws Exception {
        jdbc.update("UPDATE promoters SET email = 'recordatorios@example.com' WHERE id = ?", PROMOTER);
        create("{\"type\":\"REMINDER\",\"title\":\"Prueba de sonido\",\"reminderMinutesBefore\":60,\"startAt\":\""
                + Instant.now().plusSeconds(600) + "\"}");
        sendReminders.execute();
        sendReminders.execute();
        assertThat(Arrays.stream(ExternalServices.SMTP.getReceivedMessages()).map(GreenMailUtil::getBody)
                .filter(body -> body.contains("Prueba de sonido"))).hasSize(1);
    }

    private String create(String body) throws Exception {
        return expect(send(post(ENTRIES), body), 201).get("id").asText();
    }

    private JsonNode view(String from, String to, String type) throws Exception {
        return expect(get("/api/v1/agenda/view").param("from", from).param("to", to).param("types", type)
                .with(promoter(PROMOTER)), 200).get("items");
    }

    private List<String> starts(String from, String to, String type) throws Exception {
        List<String> starts = new ArrayList<>();
        view(from, to, type).forEach(item -> starts.add(item.get("startAt").asText()));
        return starts;
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }
}
