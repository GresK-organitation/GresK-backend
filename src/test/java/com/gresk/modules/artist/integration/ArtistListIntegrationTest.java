package com.gresk.modules.artist.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * GET /api/v1/artists/me sobre PostgreSQL real (Testcontainers, migraciones reales):
 * caché numérico y resumen de actividad (próximo/último bolo, contratos abiertos).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class ArtistListIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Promotora y cuenta de la semilla V9
    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    private static final UUID BUSY    = UUID.fromString("a0000000-0000-0000-0000-000000000001");
    private static final UUID QUIET   = UUID.fromString("a0000000-0000-0000-0000-000000000002");
    private static final UUID FOREIGN = UUID.fromString("a0000000-0000-0000-0000-000000000003");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM event_artists");
        jdbc.update("DELETE FROM bookings WHERE artist_id IN (?, ?, ?)", BUSY, QUIET, FOREIGN);
        jdbc.update("DELETE FROM contracts WHERE linked_artist_id IN (?, ?, ?)", BUSY, QUIET, FOREIGN);
        jdbc.update("DELETE FROM artists WHERE id IN (?, ?, ?)", BUSY, QUIET, FOREIGN);

        artist(BUSY, PROMOTER, "Busy Band", "800–1.200€");
        artist(QUIET, PROMOTER, "Quiet Act", "a convenir");
        artist(FOREIGN, OTHER_PROMOTER, "Otra Promotora", "5.000€");

        // Próximo bolo: dos eventos futuros, el más cercano es el que debe salir
        UUID near = event("Noche cercana", "Madrid", "now() + interval '10 days'", "PUBLISHED");
        UUID far  = event("Noche lejana", "Sevilla", "now() + interval '60 days'", "PUBLISHED");
        UUID draftPast = event("Pasado", "Bilbao", "now() - interval '30 days'", "FINISHED");
        UUID cancelled = event("Cancelado", "Cádiz", "now() + interval '3 days'", "CANCELLED");
        for (UUID e : List.of(near, far, draftPast, cancelled)) {
            jdbc.update("INSERT INTO event_artists (event_id, position, artist_id) VALUES (?, 0, ?)", e, BUSY);
        }

        // Un booking confirmado futuro, aún más cercano que los eventos
        jdbc.update("""
                INSERT INTO bookings (id, promoter_id, artist_id, venue_name, venue_country, venue_city, event_date, status)
                VALUES (?, ?, ?, 'Sala Apolo', 'España', 'Barcelona', now() + interval '4 days', 'CONFIRMED')
                """, UUID.randomUUID(), PROMOTER, BUSY);

        // Contratos: uno en borrador y uno firmado (solo el borrador cuenta como abierto)
        contract(BUSY, "DRAFT", "REF-1");
        contract(BUSY, "SIGNED", "REF-2");
    }

    @Test
    @DisplayName("El listado devuelve caché numérico y resumen de actividad")
    void listsArtistsWithFeeRangeAndSummary() throws Exception {
        JsonNode body = list(PROMOTER);

        // La semilla trae más artistas de la promotora; lo que no puede salir es el de otra promotora.
        List<String> names = new java.util.ArrayList<>();
        body.forEach(a -> names.add(a.get("name").asText()));
        assertThat(names).contains("Busy Band", "Quiet Act").doesNotContain("Otra Promotora");

        JsonNode busy = byName(body, "Busy Band");
        assertThat(busy.get("feeMin").decimalValue()).isEqualByComparingTo("800");
        assertThat(busy.get("feeMax").decimalValue()).isEqualByComparingTo("1200");

        JsonNode summary = busy.get("summary");
        assertThat(summary.get("nextKind").asText()).isEqualTo("BOOKING");   // el más cercano
        assertThat(summary.get("nextTitle").asText()).isEqualTo("Sala Apolo");
        assertThat(summary.get("nextCity").asText()).isEqualTo("Barcelona");
        assertThat(summary.get("nextDate").asText()).isNotBlank();
        assertThat(summary.get("lastEventDate").asText()).isNotBlank();      // el evento FINISHED
        assertThat(summary.get("openContracts").asInt()).isEqualTo(1);
        assertThat(summary.get("pendingDocAlerts").asInt()).isZero();
    }

    @Test
    @DisplayName("Un artista sin actividad ni caché interpretable trae resumen vacío")
    void quietArtistHasEmptySummary() throws Exception {
        JsonNode quiet = byName(list(PROMOTER), "Quiet Act");

        assertThat(quiet.get("feeMin").isNull()).isTrue();
        assertThat(quiet.get("feeMax").isNull()).isTrue();
        JsonNode summary = quiet.get("summary");
        assertThat(summary.get("nextKind").isNull()).isTrue();
        assertThat(summary.get("nextDate").isNull()).isTrue();
        assertThat(summary.get("lastEventDate").isNull()).isTrue();
        assertThat(summary.get("openContracts").asInt()).isZero();
    }

    @Test
    @DisplayName("Un usuario sin rol PROMOTER recibe 403")
    void nonPromoterIsForbidden() throws Exception {
        mvc.perform(get("/api/v1/artists/me").with(authentication(auth(PROMOTER, "ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Cambiar el estado recalcula la lista y no toca el caché")
    void changingStatusKeepsFee() throws Exception {
        mvc.perform(patch("/api/v1/artists/{id}/status", BUSY)
                        .with(authentication(auth(PROMOTER, "ROLE_PROMOTER")))
                        .contentType("application/json")
                        .content("{\"status\":\"NEGOTIATING\"}"))
                .andExpect(status().isOk());

        JsonNode busy = byName(list(PROMOTER), "Busy Band");
        assertThat(busy.get("status").asText()).isEqualTo("NEGOTIATING");
        assertThat(busy.get("feeMin").decimalValue()).isEqualByComparingTo("800");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private JsonNode list(UUID promoter) throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/artists/me")
                        .with(authentication(auth(promoter, "ROLE_PROMOTER"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private static JsonNode byName(JsonNode artists, String name) {
        for (JsonNode a : artists) {
            if (name.equals(a.get("name").asText())) return a;
        }
        throw new AssertionError("No aparece el artista " + name);
    }

    private static UsernamePasswordAuthenticationToken auth(UUID principalId, String role) {
        return new UsernamePasswordAuthenticationToken(
                principalId.toString(), null, List.of(new SimpleGrantedAuthority(role)));
    }

    private void artist(UUID id, UUID promoter, String name, String fee) {
        jdbc.update("""
                INSERT INTO artists (id, promoter_id, name, origin, contact, fee, fee_min, fee_max)
                VALUES (?, ?, ?, 'Madrid, ES', ?, ?, NULL, NULL)
                """, id, promoter, name, name.toLowerCase().replace(' ', '.') + "@test.com", fee);
        // El caché numérico lo calcula la aplicación al guardar; aquí lo fijamos como lo haría ArtistFee.
        com.gresk.modules.artist.domain.model.valueobject.ArtistFee.of(fee).range().ifPresent(r ->
                jdbc.update("UPDATE artists SET fee_min = ?, fee_max = ? WHERE id = ?", r.min(), r.max(), id));
    }

    private UUID event(String title, String city, String dateSql, String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO events (id, title, promoter_id, status, event_date, venue_city_snapshot) VALUES (?, ?, ?, ?, "
                + dateSql + ", ?)", id, title, PROMOTER, status, city);
        return id;
    }

    private void contract(UUID artistId, String status, String ref) {
        jdbc.update("""
                INSERT INTO contracts (id, promoter_id, type, reference_number, status, linked_artist_id)
                VALUES (?, ?, 'PERFORMANCE', ?, ?, ?)
                """, UUID.randomUUID(), PROMOTER, ref, status, artistId);
    }
}
