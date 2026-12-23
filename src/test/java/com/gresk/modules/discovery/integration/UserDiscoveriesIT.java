package com.gresk.modules.discovery.integration;

import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** El registro personal de artistas descubiertos. */
class UserDiscoveriesIT extends CommunityIntegrationTest {

    private static final String URL = "/api/v1/users/me/discoveries";

    private final UUID fan = UUID.randomUUID();

    @Test
    @DisplayName("El primer descubrimiento congela el tamaño del artista; los siguientes solo suman la acción")
    void descubrir() throws Exception {
        UUID artist = artist("Mourn");
        profile(artist, "MICRO", 5);

        JsonNode created = expect(register(artist, "SAVE"), 201);
        assertThat(created.get("artistName").asText()).isEqualTo("Mourn");
        assertThat(created.get("sizeTierAtDiscovery").asText()).isEqualTo("MICRO");
        assertThat(created.get("levelAtDiscovery").asInt()).isEqualTo(3);
        assertThat(created.get("earlyStamp").asText()).isEqualTo("NONE");

        jdbc.update("UPDATE artist_discovery_profile SET size_tier = 'GROWING' WHERE artist_id = ?", artist);
        JsonNode again = expect(register(artist, "LISTEN"), 200);
        assertThat(again.get("sizeTierAtDiscovery").asText()).isEqualTo("MICRO");
        assertThat(again.get("sizeTierNow").asText()).isEqualTo("GROWING");
        assertThat(again.get("earlyStamp").asText()).isEqualTo("GREW");
        assertThat(again.get("sources")).extracting(JsonNode::asText).containsExactly("LISTEN", "SAVE");

        expect(delete(URL + "/" + artist + "/sources/SAVE").with(fan(fan)), 204);
        assertThat(sourcesOf(artist)).isEqualTo(1);
    }

    @Test
    @DisplayName("Quien vio al artista en directo después de descubrirlo lleva el sello ATTENDED")
    void selloDeAsistencia() throws Exception {
        UUID artist = artist("Mourn");
        expect(register(artist, "FICHA"), 201);
        UUID event = event(artist, java.time.Instant.now(), 41.4, 2.1);
        jdbc.update("""
                INSERT INTO passport_stamps (id, user_id, ticket_id, event_id, venue_capacity_snapshot, event_date)
                VALUES (?, ?, ?, ?, 100, now() + interval '1 hour')""", UUID.randomUUID(), fan, UUID.randomUUID(), event);
        assertThat(expect(register(artist, "FICHA"), 200).get("earlyStamp").asText()).isEqualTo("ATTENDED");
    }

    @Test
    void laListaVaPorPaginasYLosUltimosPrimero() throws Exception {
        for (String name : List.of("Primera", "Segunda", "Tercera")) expect(register(artist(name), "SAVE"), 201);
        JsonNode page = expect(get(URL).param("size", "2").with(fan(fan)), 200);
        assertThat(page.get("total").asInt()).isEqualTo(3);
        assertThat(page.get("content")).extracting(item -> item.get("artistName").asText()).containsExactly("Tercera", "Segunda");
    }

    @Test
    void variosToquesALaVez_apuntanUnSoloDescubrimiento() throws Exception {
        UUID artist = artist("Mourn");
        assertThat(Concurrently.run(Stream.generate(() -> statusOf(register(artist, "SAVE"))).limit(5).toList())).containsOnlyOnce(201).containsOnly(200, 201);
        assertThat(sourcesOf(artist)).isEqualTo(1);
    }

    @Test
    void unArtistaQueNoExiste_404_yMasDeCincuentaAlDia_429() throws Exception {
        assertThat(expect(register(UUID.randomUUID(), "SAVE"), 404).get("code").asText()).isEqualTo("ARTIST_NOT_FOUND");
        for (int i = 0; i < 50; i++) {
            jdbc.update("INSERT INTO user_artist_discovery (id, user_id, artist_id, size_tier_at_discovery) VALUES (?, ?, ?, 'MICRO')",
                    UUID.randomUUID(), fan, UUID.randomUUID());
        }
        assertThat(expect(register(artist("Mourn"), "SAVE"), 429).get("code").asText()).isEqualTo("DAILY_DISCOVERY_CAP_EXCEEDED");
    }

    private int sourcesOf(UUID artist) {
        return jdbc.queryForObject("""
                SELECT count(*) FROM user_artist_discovery_sources s JOIN user_artist_discovery d ON d.id = s.discovery_id
                WHERE d.user_id = ? AND d.artist_id = ?""", Integer.class, fan, artist);
    }

    private MockHttpServletRequestBuilder register(UUID artist, String source) {
        return post(URL).with(fan(fan)).contentType("application/json")
                .content("{\"artistId\": \"" + artist + "\", \"source\": \"" + source + "\"}");
    }
}
