package com.gresk.modules.curation.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Listas de punta a punta: crearlas, ordenarlas, enseñarlas y seguirlas. */
class CuratedListsIT extends CommunityIntegrationTest {

    private static final String LISTS = "/api/v1/lists";

    private UUID ana;
    private UUID berta;

    @BeforeEach
    void personas() {
        ana = user("Madrid");
        berta = user("Madrid");
    }

    @Test
    @DisplayName("Añadir, ordenar y quitar elementos guarda siempre posiciones seguidas")
    void elementos() throws Exception {
        String list = list(ana, "PRIVATE");
        for (int i = 0; i < 3; i++) add(ana, list, journalEntry(ana));
        List<String> items = items(expect(get(LISTS + "/" + list).with(fan(ana)), 200));
        assertThat(items).hasSize(3);

        List<String> reversed = new ArrayList<>(items);
        Collections.reverse(reversed);
        String body = reversed.stream().map(id -> "\"" + id + "\"").collect(Collectors.joining(",", "{\"itemIds\": [", "]}"));
        assertThat(items(expect(put(LISTS + "/" + list + "/items/reorder").with(fan(ana)).contentType("application/json").content(body), 200)))
                .isEqualTo(reversed);

        expect(delete(LISTS + "/" + list + "/items/" + reversed.getFirst()).with(fan(ana)), 200);
        expect(delete(LISTS + "/" + list + "/items/" + reversed.getFirst()).with(fan(ana)), 404);
        JsonNode left = expect(get(LISTS + "/" + list).with(fan(ana)), 200);
        assertThat(items(left)).isEqualTo(reversed.subList(1, 3));
        assertThat(left.get("items").findValuesAsText("position")).containsExactly("0", "1");
    }

    @Test
    void loQueNoExisteOEstaRepetidoNoSeAnade() throws Exception {
        String list = list(ana, "PRIVATE");
        UUID entry = journalEntry(ana);
        add(ana, list, entry);
        assertThat(expect(item(ana, list, entry), 409).get("code").asText()).isEqualTo("DUPLICATE_LIST_ITEM");
        assertThat(expect(item(ana, list, UUID.randomUUID()), 404).get("code").asText()).isEqualTo("REFERENCED_ENTRY_NOT_FOUND");
    }

    @Test
    @DisplayName("Una lista pública se descubre y se sigue; seguirla dos veces cuenta una")
    void seguir() throws Exception {
        String list = list(ana, "PUBLIC");
        assertThat(discovered(berta)).contains(list);
        expect(post(LISTS + "/" + list + "/follow").with(fan(berta)), 204);
        expect(post(LISTS + "/" + list + "/follow").with(fan(berta)), 204);
        assertThat(expect(get(LISTS + "/" + list + "/followers").with(fan(ana)), 200).get("total").asInt()).isEqualTo(1);
        assertThat(expect(get("/api/v1/users/me/following-lists").with(fan(berta)), 200).at("/content/0/listId").asText()).isEqualTo(list);

        expect(delete(LISTS + "/" + list + "/follow").with(fan(berta)), 204);
        assertThat(expect(get("/api/v1/users/me/following-lists").with(fan(berta)), 200).get("total").asInt()).isZero();
    }

    @Test
    void editarYBorrar() throws Exception {
        String list = list(ana, "PUBLIC");
        JsonNode updated = expect(put(LISTS + "/" + list).with(fan(ana)).contentType("application/json")
                .content("{\"title\": \"Otra\", \"visibility\": \"PRIVATE\"}"), 200);
        assertThat(updated.get("title").asText()).isEqualTo("Otra");
        assertThat(discovered(berta)).doesNotContain(list);
        assertThat(expect(get(LISTS + "/mine").with(fan(ana)), 200).get("total").asInt()).isEqualTo(1);

        expect(delete(LISTS + "/" + list).with(fan(ana)), 204);
        assertThat(expect(get(LISTS + "/" + list).with(fan(ana)), 404).get("code").asText()).isEqualTo("CURATED_LIST_NOT_FOUND");
    }

    @Test
    @DisplayName("Lo que no puedo ver responde como si no existiera, y las listas que sigo desaparecen si dejan de ser públicas")
    void privacidad() throws Exception {
        String secret = list(ana, "PRIVATE");
        String shared = list(ana, "PUBLIC");
        expect(get(LISTS + "/" + secret).with(fan(berta)), 404);
        expect(post(LISTS + "/" + secret + "/follow").with(fan(berta)), 404);
        expect(delete(LISTS + "/" + shared).with(fan(berta)), 404);
        expect(item(berta, shared, journalEntry(berta)), 404);

        String own = list(berta, "PRIVATE");
        assertThat(expect(item(berta, own, journalEntry(ana)), 404).get("code").asText()).isEqualTo("REFERENCED_ENTRY_NOT_FOUND");

        expect(post(LISTS + "/" + shared + "/follow").with(fan(berta)), 204);
        jdbc.update("INSERT INTO user_privacy_settings (user_id, is_private, updated_at) VALUES (?, true, now())", ana);
        assertThat(discovered(berta)).doesNotContain(shared);
        assertThat(followed(berta)).isZero();
        expect(get(LISTS + "/" + shared).with(fan(berta)), 404);

        jdbc.update("INSERT INTO user_follows (follower_id, followee_id, followed_at) VALUES (?, ?, now())", berta, ana);
        assertThat(discovered(berta)).contains(shared);
        assertThat(followed(berta)).isEqualTo(1);

        jdbc.update("UPDATE curated_lists SET visibility = 'PRIVATE' WHERE id = ?::uuid", shared);
        assertThat(followed(berta)).isZero();
    }

    @Test
    @DisplayName("Añadir varios elementos y seguir la lista varias veces a la vez no pierde ni repite nada")
    void aLaVez() throws Exception {
        String list = list(ana, "PUBLIC");
        List<Callable<Integer>> adds = new ArrayList<>();
        List<Callable<Integer>> follows = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            adds.add(statusOf(item(ana, list, journalEntry(ana))));
            follows.add(statusOf(post(LISTS + "/" + list + "/follow").with(fan(berta))));
        }
        assertThat(Concurrently.run(adds)).containsOnly(201);
        assertThat(Concurrently.run(follows)).containsOnly(204);

        assertThat(expect(get(LISTS + "/" + list).with(fan(ana)), 200).get("items").findValuesAsText("position"))
                .containsExactly("0", "1", "2", "3");
        assertThat(followed(berta)).isEqualTo(1);
    }

    private int followed(UUID who) throws Exception {
        return expect(get("/api/v1/users/me/following-lists").with(fan(who)), 200).get("total").asInt();
    }

    private String list(UUID owner, String visibility) throws Exception {
        return expect(post(LISTS).with(fan(owner)).contentType("application/json")
                .content("{\"title\": \"Lo mejor\", \"visibility\": \"" + visibility + "\"}"), 201).get("listId").asText();
    }

    private UUID journalEntry(UUID author) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO journal_entries (id, user_id, artist_name, approx_date, date_precision, visibility, created_at, updated_at)
                VALUES (?, ?, 'Mourn', '2024-05-01', 'EXACT_DATE', 'PRIVATE', now(), now())""", id, author);
        return id;
    }

    private static org.springframework.test.web.servlet.RequestBuilder item(UUID who, String list, UUID entry) {
        return post(LISTS + "/" + list + "/items").with(fan(who)).contentType("application/json")
                .content("{\"entryType\": \"JOURNAL_ENTRY\", \"entryId\": \"" + entry + "\"}");
    }

    private void add(UUID who, String list, UUID entry) throws Exception {
        expect(item(who, list, entry), 201);
    }

    private String discovered(UUID who) throws Exception {
        return expect(get(LISTS + "/discover").param("size", "100").with(fan(who)), 200).toString();
    }

    private static List<String> items(JsonNode list) {
        return list.get("items").findValuesAsText("itemId");
    }
}
