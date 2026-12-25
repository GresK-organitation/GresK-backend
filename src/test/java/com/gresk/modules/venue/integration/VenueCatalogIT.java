package com.gresk.modules.venue.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.PlaceSearchPort;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Del alta de una sala a su verificación, contra PostgreSQL. */
class VenueCatalogIT extends AbstractIntegrationTest {

    /** Promotoras de los datos de prueba (db/test-data). */
    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private VenueApi api;
    @Autowired private VenueRepository venues;
    @Autowired private TransactionTemplate transaction;
    @Autowired private PlaceSearchPort places;

    @Test
    @DisplayName("La promotora propone la sala y completa su ficha; al verificarla, solo la edita el equipo")
    void propuestaFichaYVerificacion() throws Exception {
        String id = propose("Sala " + UUID.randomUUID(), null);
        String venue = "/api/v1/venues/" + id;

        json(post(venue + "/capacity-configurations").with(promoter(PROMOTER)),
                "{\"code\":\"pista\",\"label\":\"Pista\",\"layout\":\"STANDING\",\"maxCapacity\":900}", 201);
        json(put(venue + "/curfew").with(promoter(PROMOTER)), "{\"hardCutoff\":\"03:00\",\"maxDecibels\":100,\"restrictedDays\":[\"SUNDAY\"]}", 200);
        json(put(venue + "/loading-dock").with(promoter(PROMOTER)), "{\"accessHeightMeters\":3.5,\"accessWidthMeters\":2.5,"
                + "\"maxVehicleWeightKg\":3500,\"windowStart\":\"10:00\",\"windowEnd\":\"14:00\",\"dockCount\":1}", 200);
        json(put(venue + "/evacuation-plan").with(admin()), "{\"documentAssetId\":\"plan\",\"certifiedCapacity\":800,\"lastReviewedAt\":\"2026-01-10\"}", 200);
        json(put(venue + "/license").with(admin()), "{\"licenseNumber\":\"L1\",\"type\":\"SPECTACLE_PUBLIC\",\"issuingAuthority\":\"Ajuntament\","
                + "\"validFrom\":\"2026-01-01\",\"validUntil\":\"2099-01-01\"}", 200);
        json(post(venue + "/verify").with(admin()), "", 200);

        JsonNode sheet = json(get(venue).with(promoter(OTHER)), "", 200);
        assertThat(sheet.at("/capacityConfigurations/0/code").asText()).isEqualTo("PISTA");
        assertThat(sheet.at("/curfewPolicy/hardCutoff").asText()).isEqualTo("03:00:00");
        assertThat(sheet.at("/curfewPolicy/restrictedDays/0").asText()).isEqualTo("SUNDAY");
        assertThat(sheet.at("/loadingDockSpec/accessHeightMeters").asDouble()).isEqualTo(3.5);
        assertThat(sheet.at("/evacuationPlan/certifiedCapacity").asInt()).isEqualTo(800);
        assertThat(sheet.at("/licenses/0/currentlyValid").asBoolean()).isTrue();
        assertThat(sheet.get("verificationStatus").asText()).isEqualTo("VERIFIED");
        assertThat(api.getCapacity(UUID.fromString(id), "PISTA").maxCapacity()).isEqualTo(900);

        JsonNode rejected = json(put(venue + "/curfew").with(promoter(PROMOTER)), "{\"hardCutoff\":\"05:00\"}", 403);
        assertThat(rejected.get("code").asText()).isEqualTo("VENUE_NOT_EDITABLE");
    }

    @Test
    @DisplayName("El catálogo sale por páginas, en orden alfabético y filtrado por nombre, ciudad y estado")
    void catalogoPaginado() throws Exception {
        String tag = "zz" + UUID.randomUUID().toString().substring(0, 8);
        for (String letter : List.of("C", "A", "B")) propose(tag + " " + letter, null);

        JsonNode first = json(get("/api/v1/venues").param("q", tag.toUpperCase()).param("size", "2").with(promoter(OTHER)), "", 200);
        JsonNode second = json(get("/api/v1/venues").param("q", tag).param("size", "2").param("page", "1").with(promoter(OTHER)), "", 200);

        assertThat(first.get("total").asInt()).isEqualTo(3);
        assertThat(first.get("content").findValuesAsText("name")).containsExactly(tag + " A", tag + " B");
        assertThat(second.get("content").findValuesAsText("name")).containsExactly(tag + " C");
        assertThat(json(get("/api/v1/venues").param("q", tag).param("status", "VERIFIED").with(admin()), "", 200).get("total").asInt()).isZero();
    }

    @Test
    @DisplayName("El mismo sitio de Google no se duplica, y el buscador lo da una sola vez")
    void mismoSitio_unaSola() throws Exception {
        String place = "place-" + UUID.randomUUID();
        String name = "Única " + UUID.randomUUID();
        String id = propose(name, place);
        assertThat(propose("Otro nombre", place)).isEqualTo(id);

        when(places.search(name)).thenReturn(List.of(
                new PlaceSearchPort.Place(place, name, "Carrer 1", "Barcelona", "España", null, null),
                new PlaceSearchPort.Place("nuevo", "Nueva", "Carrer 2", "Barcelona", "España", null, null)));
        JsonNode results = json(get("/api/v1/venues/search").param("q", name).with(promoter(PROMOTER)), "", 200);
        assertThat(results.findValuesAsText("externalPlaceId")).containsExactly(place, "nuevo");
        assertThat(results.findValuesAsText("alreadyInCatalog")).containsExactly("true", "false");
    }

    @Test
    @DisplayName("Las notas son privadas; sobre una sala que no existe, 404")
    void notasPrivadas() throws Exception {
        String profile = "/api/v1/venues/" + propose("Con notas", null) + "/profile";
        json(put(profile).with(promoter(PROMOTER)), "{\"internalNotes\":\"Primera\",\"tags\":[\"fiable\"]}", 200);
        json(put(profile).with(promoter(PROMOTER)), "{\"internalNotes\":\"Segunda\",\"tags\":[\"fiable\",\"céntrica\"]}", 200);

        JsonNode mine = json(get(profile).with(promoter(PROMOTER)), "", 200);
        assertThat(mine.get("internalNotes").asText()).isEqualTo("Segunda");
        assertThat(mine.get("tags")).hasSize(2);
        json(get(profile).with(promoter(OTHER)), "", 404);
        JsonNode missing = json(put("/api/v1/venues/" + UUID.randomUUID() + "/profile").with(promoter(PROMOTER)), "{\"internalNotes\":\"x\"}", 404);
        assertThat(missing.get("code").asText()).isEqualTo("VENUE_NOT_FOUND");
    }

    @Test
    @DisplayName("Dos ediciones a la vez: la segunda no pisa a la primera")
    void edicionesSimultaneas_laSegundaFalla() throws Exception {
        VenueId id = VenueId.of(propose("Concurrente", null));

        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            Venue mine = venues.findById(id).orElseThrow();
            CompletableFuture.runAsync(() -> transaction.executeWithoutResult(other -> verify(id))).join();
            mine.verify(UUID.randomUUID());
            venues.save(mine);
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(jdbc.queryForObject("SELECT version FROM venues WHERE id = ?", Long.class, id.value())).isEqualTo(1);
    }

    private void verify(VenueId id) {
        Venue venue = venues.findById(id).orElseThrow();
        venue.verify(UUID.randomUUID());
        venues.save(venue);
    }

    private String propose(String name, String placeId) throws Exception {
        String place = placeId == null ? "" : ",\"externalPlaceId\":\"" + placeId + "\"";
        return json(post("/api/v1/venues").with(promoter(PROMOTER)), "{\"name\":\"" + name
                + "\",\"street\":\"Carrer 1\",\"city\":\"Barcelona\",\"country\":\"España\"" + place + "}", 201).get("id").asText();
    }

    private JsonNode json(MockHttpServletRequestBuilder request, String body, int expected) throws Exception {
        var response = mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse();
        String content = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(content).isEqualTo(expected);
        return mapper.readTree(content);
    }
}
