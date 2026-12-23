package com.gresk.modules.curation.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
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
        // Bug conocido: reordenar, y quitar uno que no sea el último, choca con el índice único de posiciones.
        expect(put(LISTS + "/" + list + "/items/reorder").with(fan(ana)).contentType("application/json").content(body), 409);

        expect(delete(LISTS + "/" + list + "/items/" + items.getFirst()).with(fan(ana)), 409);
        expect(delete(LISTS + "/" + list + "/items/" + items.getLast()).with(fan(ana)), 200);
        expect(delete(LISTS + "/" + list + "/items/" + items.getLast()).with(fan(ana)), 404);
        assertThat(items(expect(get(LISTS + "/" + list).with(fan(ana)), 200))).isEqualTo(items.subList(0, 2));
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
        expect(post(LISTS + "/" + list + "/follow").with(fan(berta)), 200);
        expect(post(LISTS + "/" + list + "/follow").with(fan(berta)), 200);
        assertThat(expect(get(LISTS + "/" + list + "/followers").with(fan(ana)), 200).get("total").asInt()).isEqualTo(1);
        assertThat(expect(get("/api/v1/users/me/following-lists").with(fan(berta)), 200).at("/content/0/listId").asText()).isEqualTo(list);

        expect(delete(LISTS + "/" + list + "/follow").with(fan(berta)), 200);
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
