package com.gresk.modules.rider.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.rider.application.port.in.SendRiderAlertsUseCase;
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
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Del borrador del rider al checklist del concierto y sus avisos, por HTTP y contra PostgreSQL. */
class RiderLifecycleIT extends CommunityIntegrationTest {

    private static final String RIDERS = "/api/v1/riders";
    private static final String STAGE = "{\"stageDimensions\":{\"widthMeters\":8,\"depthMeters\":6}}";

    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private SendRiderAlertsUseCase sendAlerts;

    @Test
    @DisplayName("Los datos generales se sustituyen, salvo lo que no se envía de nombre, personal, medidas y plano")
    void datosGenerales() throws Exception {
        String url = RIDERS + "/" + rider(artist("Datos"));
        JsonNode full = expect(send(put(url), """
                {"name":" Gira ","soundCheckDurationMinutes":45,"soundCheckNotes":"Sin público","additionalNotes":"Nota","hospitalityNotes":"Sin gluten",
                 "staff":[{"role":"Voz","name":"Ana"},{"role":"Bajo","name":"Leo"}],
                 "stageDimensions":{"widthMeters":8,"depthMeters":6,"minHeightMeters":3,"powerOutlets":6,"hasDrumRiser":true},
                 "stageElements":[{"type":"DRUM_KIT","xPercent":50,"yPercent":20.5,"rotationDegrees":90,"label":"Batería"},
                                  {"type":"MONITOR","xPercent":10,"yPercent":80}]}"""), 200);
        assertThat(full.get("name").asText()).isEqualTo("Gira");
        assertThat(full.get("staff").findValuesAsText("name")).containsExactly("Ana", "Leo");

        JsonNode partial = expect(send(put(url), "{\"soundCheckNotes\":\" \"}"), 200);
        assertThat(partial.get("name").asText()).isEqualTo("Gira");
        assertThat(partial.get("soundCheckDurationMinutes").isNull()).isTrue();
        assertThat(partial.get("soundCheckNotes").isNull()).isTrue();
        assertThat(partial.get("hospitalityNotes").isNull()).isTrue();
        JsonNode read = expect(mine(get(url)), 200);
        assertThat(read.get("staff")).hasSize(2);
        assertThat(read.at("/stageDimensions/powerOutlets").asInt()).isEqualTo(6);
        assertThat(read.at("/stageDimensions/hasDrumRiser").asBoolean()).isTrue();
        assertThat(read.get("stageElements").findValuesAsText("type")).containsExactly("DRUM_KIT", "MONITOR");
        assertThat(read.at("/stageElements/0/yPercent").asDouble()).isEqualTo(20.5);
        assertThat(read.at("/stageElements/0/elementId").asText()).isEqualTo(full.at("/stageElements/0/elementId").asText());
        assertThat(read.at("/stageElements/1/rotationDegrees").asInt()).isZero();
    }

    @Test
    @DisplayName("La alternativa de un ítem se propone y se decide una vez, y deja de valer si cambia lo que se pide")
    void sustituciones() throws Exception {
        String url = RIDERS + "/" + rider(artist("Cambios"));
        JsonNode created = expect(send(post(url + "/line-items"), item("BACKLINE", "Ampli", 1, true)), 201);
        assertThat(created.get("fulfillmentSource").asText()).isEqualTo("UNRESOLVED");
        assertThat(created.at("/attributes/brand").asText()).isEqualTo("Fender");
        String item = url + "/line-items/" + created.get("id").asText();

        assertThat(problem(send(post(item + "/substitution/decision"), "{\"approve\":true}"), 409)).isEqualTo("SUBSTITUTION_NOT_PROPOSED");
        JsonNode proposed = expect(send(post(item + "/substitution"),
                "{\"proposedAlternative\":\"Vox AC30\",\"proposedBy\":\"PROMOTER\",\"notes\":\"Hay en sala\"}"), 200);
        assertThat(proposed.at("/lineItems/0/equivalence/requestedSpec").asText()).isEqualTo("Ampli");
        assertThat(proposed.at("/lineItems/0/equivalence/status").asText()).isEqualTo("PROPOSED");
        JsonNode approved = expect(send(post(item + "/substitution/decision"), "{\"approve\":true}"), 200);
        assertThat(approved.at("/lineItems/0/equivalence/status").asText()).isEqualTo("APPROVED");
        assertThat(problem(send(post(item + "/substitution/decision"), "{\"approve\":false}"), 409)).isEqualTo("SUBSTITUTION_ALREADY_DECIDED");

        JsonNode sourced = expect(send(post(item + "/fulfillment"), "{\"fulfillmentSource\":\"VENUE_STOCK\"}"), 200);
        assertThat(sourced.at("/lineItems/0/fulfillmentSource").asText()).isEqualTo("VENUE_STOCK");

        JsonNode more = expect(send(put(item), item("BACKLINE", "Ampli", 2, false)), 200);
        assertThat(more.at("/lineItems/0/quantity").asInt()).isEqualTo(2);
        assertThat(more.at("/lineItems/0/equivalence/status").asText()).as("se pide lo mismo").isEqualTo("APPROVED");
        JsonNode other = expect(send(put(item), item("BACKLINE", "Ampli de bajo", 2, false)), 200);
        assertThat(other.at("/lineItems/0/equivalence").isNull()).isTrue();
        assertThat(other.at("/lineItems/0/fulfillmentSource").asText()).isEqualTo("VENUE_STOCK");

        expect(mine(delete(item)), 204);
        assertThat(problem(send(post(item + "/fulfillment"), "{\"fulfillmentSource\":\"VENUE_STOCK\"}"), 404)).isEqualTo("RIDER_LINE_ITEM_NOT_FOUND");
    }

    @Test
    @DisplayName("Para darlo por listo hacen falta ítems y, si hay técnica, las medidas del escenario")
    void publicar() throws Exception {
        String url = RIDERS + "/" + rider(artist("Listo"));
        assertThat(problem(mine(post(url + "/publish")), 422)).isEqualTo("RIDER_INCOMPLETE");
        expect(send(post(url + "/line-items"), item("CATERING", "Agua", 6, true)), 201);
        expect(send(post(url + "/line-items"), item("SOUND_PA", "PA", 1, true)), 201);
        assertThat(problem(mine(post(url + "/publish")), 422)).isEqualTo("RIDER_INCOMPLETE");
        expect(send(put(url), STAGE), 200);
        assertThat(expect(mine(post(url + "/publish")), 200).get("status").asText()).isEqualTo("PUBLISHED");
        assertThat(problem(mine(post(url + "/publish")), 409)).isEqualTo("RIDER_ALREADY_PUBLISHED");
    }

    @Test
    @DisplayName("La copia es un borrador sin nada resuelto ni compartido")
    void copiar() throws Exception {
        String original = ready(artist("Copia"));
        expect(mine(post(RIDERS + "/" + original + "/share-link")), 200);
        JsonNode source = expect(mine(get(RIDERS + "/" + original)), 200);
        expect(send(post(RIDERS + "/" + original + "/line-items/" + source.at("/lineItems/0/id").asText() + "/fulfillment"),
                "{\"fulfillmentSource\":\"ARTIST_PROVIDED\"}"), 200);

        JsonNode copy = expect(mine(post(RIDERS + "/" + original + "/clone")), 201);
        assertThat(copy.get("name").asText()).isEqualTo("Rider (copia)");
        assertThat(copy.get("status").asText()).isEqualTo("DRAFT");
        assertThat(copy.get("shareToken").isNull()).isTrue();
        assertThat(copy.get("lineItems").findValuesAsText("fulfillmentSource")).containsOnly("UNRESOLVED").hasSize(2);
        assertThat(copy.get("lineItems").findValuesAsText("id")).doesNotContainAnyElementsOf(source.get("lineItems").findValuesAsText("id"));
    }

    @Test
    @DisplayName("Con el rider listo se crea el checklist del concierto, que se confirma punto a punto")
    void checklist() throws Exception {
        UUID artist = artist("Checklist");
        String draft = rider(artist);
        String rider = ready(artist);
        String event = "/api/v1/events/" + event(artist, Instant.now().plus(10, ChronoUnit.DAYS), 41.4, 2.1);

        assertThat(problem(mine(get(event + "/checklist")), 404)).isEqualTo("CHECKLIST_NOT_FOUND");
        assertThat(problem(send(post(event + "/rider"), "{\"riderId\":\"" + draft + "\"}"), 422)).isEqualTo("RIDER_INCOMPLETE");
        JsonNode linked = expect(send(post(event + "/rider"), "{\"riderId\":\"" + rider + "\"}"), 201);
        assertThat(linked.get("completionPercent").asInt()).isZero();
        assertThat(problem(send(post(event + "/rider"), "{\"riderId\":\"" + rider + "\"}"), 409)).isEqualTo("CHECKLIST_ALREADY_EXISTS");

        String entry = entry(linked, "PA").get("entryId").asText();
        String confirm = event + "/checklist/" + entry + "/confirm";
        JsonNode confirmed = expect(send(patch(confirm), "{\"confirmedNotes\":\"La pone la sala\"}"), 200);
        assertThat(confirmed.get("completionPercent").asInt()).isEqualTo(50);
        assertThat(entry(confirmed, "PA").get("confirmedNotes").asText()).isEqualTo("La pone la sala");
        assertThat(entry(confirmed, "PA").get("confirmedAt").isNull()).isFalse();
        assertThat(expect(mine(get("/api/v1/promoter/pending-riders")), 200).findValuesAsText("riderId")).contains(rider);

        JsonNode undone = expect(mine(patch(confirm)), 200);
        assertThat(entry(undone, "PA").get("confirmed").asBoolean()).isFalse();
        assertThat(entry(undone, "PA").get("confirmedNotes").isNull()).isTrue();
        assertThat(problem(mine(patch(event + "/checklist/" + UUID.randomUUID() + "/confirm")), 404)).isEqualTo("CHECKLIST_ENTRY_NOT_FOUND");

        String other = ready(artist);
        JsonNode switched = expect(send(put(event + "/checklist"), "{\"riderId\":\"" + other + "\"}"), 200);
        assertThat(switched.get("riderId").asText()).isEqualTo(other);
        assertThat(problem(send(put(event + "/checklist"), "{\"riderId\":\"" + draft + "\"}"), 422)).isEqualTo("RIDER_INCOMPLETE");
    }

    @Test
    @DisplayName("A menos de 72 horas y con algo obligatorio sin confirmar, la promotora recibe un aviso y solo uno")
    void avisos() throws Exception {
        UUID artist = artist("Aviso");
        String rider = ready(artist);
        UUID soon = event(artist, Instant.now().plus(2, ChronoUnit.DAYS), 41.4, 2.1);
        UUID later = event(artist, Instant.now().plus(8, ChronoUnit.DAYS), 41.4, 2.1);
        for (UUID event : new UUID[]{soon, later}) expect(send(post("/api/v1/events/" + event + "/rider"), "{\"riderId\":\"" + rider + "\"}"), 201);

        sendAlerts.execute();
        sendAlerts.execute();

        JsonNode alerts = expect(mine(get("/api/v1/promoter/rider-alerts")), 200);
        assertThat(alerts.findValuesAsText("eventId")).containsOnlyOnce(soon.toString()).doesNotContain(later.toString());
        String id = null;
        for (JsonNode alert : alerts.findParents("eventId")) {
            if (!alert.get("eventId").asText().equals(soon.toString())) continue;
            id = alert.get("id").asText();
            assertThat(alert.get("message").asText()).isEqualTo("El evento \"Bolo\" tiene 2 ítem(s) del rider sin confirmar en menos de 72h.");
        }
        assertThat(expect(mine(patch("/api/v1/promoter/rider-alerts/" + id + "/read")), 200).get("read").asBoolean()).isTrue();
        assertThat(expect(mine(get("/api/v1/promoter/rider-alerts")), 200).findValuesAsText("id")).doesNotContain(id);
        assertThat(expect(mine(get("/api/v1/events/" + soon + "/checklist")), 200).get("alertSentAt").isNull()).isFalse();
    }

    @Test
    @DisplayName("Los ítems, el equipo y el checklist conservan el orden en que se escribieron, también después de cambiarlos")
    void orden() throws Exception {
        UUID artist = artist("Orden");
        String url = RIDERS + "/" + ready(artist);
        for (String description : new String[]{"Zeta", "Alfa", "Media"}) expect(send(post(url + "/line-items"), item("OTHER", description, 1, false)), 201);
        JsonNode items = expect(mine(get(url)), 200).get("lineItems");
        expect(send(put(url + "/line-items/" + items.at("/0/id").asText()), item("SOUND_PA", "PA nueva", 1, true)), 200);
        expect(mine(delete(url + "/line-items/" + items.at("/3/id").asText())), 204);
        expect(send(put(url), "{\"staff\":[{\"role\":\"Voz\",\"name\":\"Zoe\"},{\"role\":\"Bajo\",\"name\":\"Ana\"}]}"), 200);

        JsonNode read = expect(mine(get(url)), 200);
        assertThat(read.get("lineItems").findValuesAsText("description")).containsExactly("PA nueva", "Agua", "Zeta", "Media");
        assertThat(read.get("staff").findValuesAsText("name")).containsExactly("Zoe", "Ana");

        String event = "/api/v1/events/" + event(artist, Instant.now().plus(10, ChronoUnit.DAYS), 41.4, 2.1);
        expect(send(post(event + "/rider"), "{\"riderId\":\"" + read.get("id").asText() + "\"}"), 201);
        expect(mine(delete(url + "/line-items/" + items.at("/1/id").asText())), 204);
        expect(send(post(url + "/line-items"), item("DIET", "Vegano", 1, true)), 201);
        JsonNode stale = expect(mine(get(event + "/checklist")), 200);
        assertThat(stale.at("/changes/added/0").asText()).isEqualTo("Vegano");
        assertThat(stale.at("/changes/removed/0").asText()).isEqualTo("Agua");
        expect(mine(put(event + "/checklist")), 200);
        assertThat(expect(mine(get(event + "/checklist")), 200).get("items").findValuesAsText("description"))
                .containsExactly("PA nueva", "Zeta", "Media", "Vegano");
    }

    @Test
    @DisplayName("Dos peticiones a la vez no crean dos checklists")
    void vincularALaVez() throws Exception {
        UUID artist = artist("Carrera");
        String body = "{\"riderId\":\"" + ready(artist) + "\"}";
        String url = "/api/v1/events/" + event(artist, Instant.now().plus(10, ChronoUnit.DAYS), 41.4, 2.1) + "/rider";
        List<Callable<Integer>> links = Stream.generate(() -> statusOf(send(post(url), body))).limit(4).toList();
        assertThat(Concurrently.run(links)).containsOnlyOnce(201).containsOnly(201, 409);
    }

    @Test
    @DisplayName("El enlace público enseña ese rider y nada interno, y deja de servir al caducar o revocarse")
    void enlacePublico() throws Exception {
        String url = RIDERS + "/" + ready(artist("Enlace"));
        String token = expect(mine(post(url + "/share-link")), 200).get("shareToken").asText();
        assertThat(token).hasSizeGreaterThanOrEqualTo(32);
        JsonNode shown = expect(get(url + "/public/" + token), 200);
        assertThat(shown.get("lineItems")).hasSize(2);
        assertThat(shown.toString()).doesNotContain(PROMOTER.toString(), token, "artistId", "fulfillmentSource");
        assertThat(expect(mine(get(url + "/share-link")), 200).get("viewCount").asInt()).isEqualTo(1);

        String another = RIDERS + "/" + ready(artist("Otro"));
        assertThat(problem(get(another + "/public/" + token), 404)).as("el token de un rider no abre otro").isEqualTo("RIDER_NOT_FOUND");
        jdbc.update("UPDATE share_links SET expires_at = now() - interval '1 minute' WHERE token = ?", token);
        expect(get(url + "/public/" + token), 404);

        String renewed = expect(mine(post(url + "/share-link")), 200).get("shareToken").asText();
        assertThat(renewed).isNotEqualTo(token);
        expect(get(url + "/public/" + renewed), 200);
        expect(mine(delete(url + "/share-link")), 204);
        expect(get(url + "/public/" + renewed), 404);
    }

    @Test
    @DisplayName("Otra promotora no puede leer ni tocar nada: para ella no existe")
    void otraPromotora() throws Exception {
        UUID artist = artist("Ajeno");
        String rider = ready(artist);
        String url = RIDERS + "/" + rider;
        String event = "/api/v1/events/" + event(artist, Instant.now().plus(10, ChronoUnit.DAYS), 41.4, 2.1);
        JsonNode checklist = expect(send(post(event + "/rider"), "{\"riderId\":\"" + rider + "\"}"), 201);
        String item = url + "/line-items/" + expect(mine(get(url)), 200).at("/lineItems/0/id").asText();
        String body = item("DIET", "x", 1, true);

        for (MockHttpServletRequestBuilder request : List.of(get(url), get(url + "/pdf"), get(url + "/share-link"), put(url).content("{}"),
                post(url + "/publish"), post(url + "/clone"), post(url + "/archive"), post(url + "/restore"), post(url + "/share-link"),
                delete(url + "/share-link"), post(url + "/line-items").content(body), put(item).content(body), delete(item),
                post(item + "/fulfillment").content("{\"fulfillmentSource\":\"VENUE_STOCK\"}"),
                post(item + "/substitution").content("{\"proposedAlternative\":\"a\",\"proposedBy\":\"PROMOTER\"}"),
                post(item + "/substitution/decision").content("{\"approve\":true}"), get("/api/v1/artists/" + artist + "/riders"),
                get(event + "/checklist"), put(event + "/checklist"), post(event + "/rider").content("{\"riderId\":\"" + rider + "\"}"),
                patch(event + "/checklist/" + checklist.at("/items/0/entryId").asText() + "/confirm"))) {
            expect(request.with(promoter(OTHER)).contentType(MediaType.APPLICATION_JSON), 404);
        }
        assertThat(expect(mine(get(url)), 200).get("lineItems")).hasSize(2);
        assertThat(expect(get(RIDERS).with(promoter(OTHER)), 200).findValuesAsText("id")).doesNotContain(rider);
    }

    private String rider(UUID artist) throws Exception {
        return expect(send(post(RIDERS), "{\"artistId\":\"" + artist + "\",\"name\":\"Rider\"}"), 201).get("id").asText();
    }

    /** Un rider listo con dos ítems obligatorios. */
    private String ready(UUID artist) throws Exception {
        String url = RIDERS + "/" + rider(artist);
        expect(send(post(url + "/line-items"), item("SOUND_PA", "PA", 1, true)), 201);
        expect(send(post(url + "/line-items"), item("CATERING", "Agua", 6, true)), 201);
        expect(send(put(url), STAGE), 200);
        return expect(mine(post(url + "/publish")), 200).get("id").asText();
    }

    private static String item(String category, String description, int quantity, boolean required) {
        return "{\"category\":\"%s\",\"description\":\"%s\",\"quantity\":%d,\"required\":%s,\"attributes\":{\"brand\":\"Fender\"},\"notes\":\"n\"}"
                .formatted(category, description, quantity, required);
    }

    private static JsonNode entry(JsonNode checklist, String description) {
        for (JsonNode entry : checklist.get("items")) if (entry.get("description").asText().equals(description)) return entry;
        throw new AssertionError("Sin punto " + description);
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request, status).get("code").asText();
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
