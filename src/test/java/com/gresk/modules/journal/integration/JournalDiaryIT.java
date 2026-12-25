package com.gresk.modules.journal.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import com.gresk.support.ExternalServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** El diario de punta a punta: escribir, subir fotos, enseñarlas a quien te sigue y moderarlas. */
class JournalDiaryIT extends CommunityIntegrationTest {

    private static final String ENTRIES = "/api/v1/journal/entries";
    private static final String REPORTS = "/api/v1/admin/journal-reports";

    private UUID ana;
    private UUID berta;
    private UUID artist;
    private UUID event;

    @BeforeEach
    void concierto() {
        ana = user("Madrid");
        berta = user("Madrid");
        artist = artist("Mourn");
        event = event(artist, Instant.now().minusSeconds(86_400), 41.9, 2.8);
    }

    @Test
    @DisplayName("Una entrada se escribe, se corrige, se lista con filtros y se borra")
    void cicloDeVida() throws Exception {
        JsonNode created = expect(post(ENTRIES).with(fan(ana)).contentType("application/json").content("""
                {"artistId": "%s", "eventId": "%s", "date": "2020-05-01", "datePrecision": "MONTH", "notes": "  Muy bien  ",
                 "criteria": [{"label": "Luces", "value": 5}], "genre": "INDIE"}""".formatted(artist, event)), 201);
        String id = created.get("entryId").asText();
        assertThat(created.get("visibility").asText()).isEqualTo("PRIVATE");
        assertThat(created.get("source").asText()).isEqualTo("MANUAL");
        assertThat(created.get("notes").asText()).isEqualTo("Muy bien");
        assertThat(created.at("/criteria/0/label").asText()).isEqualTo("Luces");

        JsonNode updated = expect(put(ENTRIES + "/" + id).with(fan(ana)).contentType("application/json")
                .content("{\"artistName\": \"Otra\", \"date\": \"2021-01-01\", \"datePrecision\": \"YEAR\", \"visibility\": \"PUBLIC\"}"), 200);
        assertThat(updated.get("artistName").asText()).isEqualTo("Otra");
        assertThat(updated.get("artistId").isNull()).isTrue();
        assertThat(updated.get("createdAt")).isEqualTo(expect(get(ENTRIES + "/" + id).with(fan(ana)), 200).get("createdAt"));

        assertThat(mine("dateFrom", "2020-12-31")).isEqualTo(1);
        assertThat(mine("dateTo", "2020-12-31")).isZero();
        assertThat(mine("genre", "INDIE")).isZero();
        assertThat(mine("artistId", artist.toString())).isZero();

        expect(delete(ENTRIES + "/" + id).with(fan(ana)), 204);
        expect(get(ENTRIES + "/" + id).with(fan(ana)), 404);
    }

    @Test
    @DisplayName("Subir y quitar fotos; un fichero que no es una imagen no llega al almacén")
    void fotos() throws Exception {
        String id = entry(ana, "PRIVATE");
        expect(multipart(ENTRIES + "/" + id + "/media")
                .file(new MockMultipartFile("file", "foto.png", "image/png", "no soy una foto".getBytes()))
                .param("mediaType", "PHOTO").with(fan(ana)), 422);
        ExternalServices.HTTP.verify(0, anyRequestedFor(urlPathMatching("/cloudinary/.*")));

        photo(ana, id);
        JsonNode second = photo(ana, id);
        assertThat(second.get("media")).hasSize(2);
        String media = second.at("/media/0/mediaId").asText();
        String kept = second.at("/media/1/mediaId").asText();
        expect(delete(ENTRIES + "/" + id + "/media/" + media).with(fan(ana)), 204);
        photo(ana, id);
        JsonNode left = expect(get(ENTRIES + "/" + id).with(fan(ana)), 200).get("media");
        assertThat(left).hasSize(2);
        assertThat(left.at("/0/mediaId").asText()).as("la nueva va al final").isEqualTo(kept);
        ExternalServices.HTTP.verify(1, postRequestedFor(urlPathMatching("/cloudinary/.*/destroy")));

        expect(delete(ENTRIES + "/" + id).with(fan(ana)), 204);
        ExternalServices.HTTP.verify(3, postRequestedFor(urlPathMatching("/cloudinary/.*/destroy")));
    }

    @Test
    @DisplayName("Dos fotos subidas a la vez se guardan las dos")
    void fotosALaVez() throws Exception {
        String id = entry(ana, "PRIVATE");
        List<Callable<Integer>> uploads = List.of(upload(ana, id), upload(ana, id));
        assertThat(Concurrently.run(uploads)).containsExactly(201, 201);
        assertThat(expect(get(ENTRIES + "/" + id).with(fan(ana)), 200).get("media")).hasSize(2);
    }

    @Test
    @DisplayName("Una entrada privada, o pública de una cuenta privada que no sigo, responde 404")
    void cuentaPrivada() throws Exception {
        String secret = entry(ana, "PRIVATE");
        String shared = entry(ana, "PUBLIC");
        expect(get(ENTRIES + "/" + secret).with(fan(berta)), 404);
        expect(delete(ENTRIES + "/" + shared).with(fan(berta)), 404);
        expect(get(ENTRIES + "/" + shared).with(fan(berta)), 200);

        jdbc.update("INSERT INTO user_privacy_settings (user_id, is_private) VALUES (?, true)", ana);
        expect(get(ENTRIES + "/" + shared).with(fan(berta)), 404);
        expect(post(ENTRIES + "/" + shared + "/reports").with(fan(berta)), 404);
        jdbc.update("INSERT INTO user_follows (follower_id, followee_id) VALUES (?, ?)", berta, ana);
        expect(get(ENTRIES + "/" + shared).with(fan(berta)), 200);
    }

    @Test
    @DisplayName("Quien te sigue ve las fotos públicas en Inicio y en la ficha del concierto; el resto, no")
    void fotosDeQuienSigues() throws Exception {
        String id = entry(ana, "PUBLIC");
        photo(ana, id);
        assertThat(following(berta)).doesNotContain(id);
        assertThat(ofEvent(berta)).doesNotContain(id);

        jdbc.update("INSERT INTO user_follows (follower_id, followee_id) VALUES (?, ?)", berta, ana);
        assertThat(following(berta)).contains(id).contains("Persona");
        assertThat(ofEvent(berta)).contains(id);
        assertThat(ofEvent(ana)).as("las propias").contains(id);
    }

    @Test
    @DisplayName("Un reporte esconde la entrada solo a quien la reporta, por muchos que lleguen; retirarla la esconde a todos menos a su autor")
    void moderacion() throws Exception {
        String id = entry(ana, "PUBLIC");
        photo(ana, id);
        UUID other = user("Madrid");
        UUID witness = user("Madrid");
        for (UUID fan : new UUID[] {berta, other, witness}) {
            jdbc.update("INSERT INTO user_follows (follower_id, followee_id) VALUES (?, ?)", fan, ana);
        }
        report(berta, id);
        report(berta, id);
        report(other, id);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM journal_entry_reports WHERE entry_id = ?", Integer.class, UUID.fromString(id))).isEqualTo(2);
        assertThat(following(berta)).doesNotContain(id);
        assertThat(following(witness)).contains(id);
        assertThat(expect(get(REPORTS).with(admin()), 200).toString()).contains(id);

        expect(post(REPORTS + "/" + id + "/remove").with(admin()), 204);
        assertThat(following(witness)).doesNotContain(id);
        assertThat(expect(get(REPORTS).with(admin()), 200).toString()).doesNotContain(id);
        expect(get(ENTRIES + "/" + id).with(fan(ana)), 200);
        expect(post(REPORTS + "/" + id + "/dismiss").with(admin()), 404);
    }

    @Test
    void descartarLosReportesLaDejaVisible() throws Exception {
        String id = entry(ana, "PUBLIC");
        report(berta, id);
        expect(post(REPORTS + "/" + id + "/dismiss").with(admin()), 204);
        expect(get(ENTRIES + "/" + id).with(fan(user("Madrid"))), 200);
        expect(get(REPORTS).with(fan(ana)), 403);
        assertThat(expect(post(ENTRIES + "/" + id + "/reports").with(fan(ana)), 422).get("code").asText()).isEqualTo("INVALID_JOURNAL_ENTRY");
    }

    @Test
    @DisplayName("Al importar varias, las que fallan no arrastran a las demás")
    void importar() throws Exception {
        JsonNode result = expect(post(ENTRIES + "/bulk").with(fan(ana)).contentType("application/json").content("""
                {"entries": [{"artistName": "Una", "date": "2019-01-01", "datePrecision": "YEAR"},
                             {"date": "2019-01-01", "datePrecision": "YEAR"}]}"""), 201);
        assertThat(result.get("created")).hasSize(1);
        assertThat(result.at("/created/0/source").asText()).isEqualTo("BULK_IMPORT");
        assertThat(result.at("/failures/0/index").asInt()).isEqualTo(1);
        assertThat(result.at("/failures/0/reason").asText()).isEqualTo("Indica el artista");
    }

    private String entry(UUID author, String visibility) throws Exception {
        return expect(post(ENTRIES).with(fan(author)).contentType("application/json").content("""
                {"artistName": "Mourn", "eventId": "%s", "date": "2024-05-01", "datePrecision": "EXACT_DATE", "visibility": "%s"}"""
                .formatted(event, visibility)), 201).get("entryId").asText();
    }

    private JsonNode photo(UUID author, String entry) throws Exception {
        return expect(multipart(ENTRIES + "/" + entry + "/media").file(image("file")).param("mediaType", "PHOTO").with(fan(author)), 201);
    }

    private Callable<Integer> upload(UUID author, String entry) {
        return statusOf(multipart(ENTRIES + "/" + entry + "/media").file(image("file")).param("mediaType", "PHOTO").with(fan(author)));
    }

    private void report(UUID who, String entry) throws Exception {
        expect(post(ENTRIES + "/" + entry + "/reports").with(fan(who)), 204);
    }

    private int mine(String filter, String value) throws Exception {
        return expect(get(ENTRIES + "/mine").param(filter, value).with(fan(ana)), 200).get("total").asInt();
    }

    private String following(UUID who) throws Exception {
        return expect(get("/api/v1/journal/following").with(fan(who)), 200).toString();
    }

    private String ofEvent(UUID who) throws Exception {
        return expect(get("/api/v1/journal/events/" + event).with(fan(who)), 200).toString();
    }
}
