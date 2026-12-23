package com.gresk.modules.passport.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** El pasaporte de punta a punta: sellos al entrar, nivel, insignias y acceso anticipado. */
class PassportIT extends CommunityIntegrationTest {

    @Autowired private ApplicationEventPublisher events;
    @Autowired private TransactionTemplate transaction;

    private UUID ana;
    private UUID event;

    @BeforeEach
    void concierto() {
        ana = user("Madrid");
        event = event(artist("Mourn"), Instant.now().minusSeconds(3_600), 41.9, 2.8);
    }

    @Test
    @DisplayName("Sin haber ido a nada, el pasaporte es Bronce y está vacío")
    void vacio() throws Exception {
        JsonNode passport = passport();
        assertThat(passport.get("currentLevel").asText()).isEqualTo("BRONZE");
        assertThat(passport.get("stamps")).isEmpty();
        assertThat(passport.get("badges")).isEmpty();
    }

    @Test
    @DisplayName("Cada entrada escaneada da un sello, aunque el evento llegue repetido, y con tres se sube a Plata")
    void sellos() throws Exception {
        TicketUsedEvent first = new TicketUsedEvent(UUID.randomUUID(), ana, event);
        use(first);
        awaitStamps(1);
        use(first);
        await().during(Duration.ofMillis(500)).atMost(Duration.ofSeconds(5)).until(() -> stamps() == 1);

        JsonNode passport = passport();
        assertThat(passport.at("/stamps/0/eventTitle").asText()).isEqualTo("Bolo");
        assertThat(passport.at("/stamps/0/venueCity").asText()).isEqualTo("Girona");
        assertThat(passport.at("/badges/0/type").asText()).isEqualTo("FIRST_CONCERT");

        use(new TicketUsedEvent(UUID.randomUUID(), ana, event));
        awaitStamps(2);
        use(new TicketUsedEvent(UUID.randomUUID(), ana, event));
        awaitStamps(3);
        assertThat(passport().get("currentLevel").asText()).isEqualTo("SILVER");
        assertThat(passport().get("badges").findValuesAsText("type")).containsExactlyInAnyOrder("FIRST_CONCERT", "LOCAL_GUARDIAN");
    }

    @Test
    @DisplayName("Revocar un sello lo quita y baja el nivel, pero no se lleva las insignias")
    void revocar() throws Exception {
        for (int i = 1; i <= 3; i++) {
            use(new TicketUsedEvent(UUID.randomUUID(), ana, event));
            awaitStamps(i);
        }
        String stamp = passport().at("/stamps/0/id").asText();
        expect(revoke(stamp).with(fan(ana)), 403);
        expect(revoke(stamp).with(admin()), 204);
        assertThat(expect(revoke(stamp).with(admin()), 409).get("code").asText()).isEqualTo("STAMP_ALREADY_REVOKED");
        assertThat(expect(revoke(UUID.randomUUID().toString()).with(admin()), 404).get("code").asText()).isEqualTo("STAMP_NOT_FOUND");
        assertThat(passport().get("currentLevel").asText()).isEqualTo("BRONZE");
        assertThat(passport().get("stamps")).hasSize(2);
        assertThat(passport().get("badges")).hasSize(2);
    }

    @Test
    @DisplayName("El acceso anticipado pide nivel, no se canjea dos veces y se acaba con el cupo")
    void accesoAnticipado() throws Exception {
        assertThat(expect(redeem(ana), 404).get("code").asText()).isEqualTo("EARLY_ACCESS_NOT_CONFIGURED");
        configure("SILVER", 1);
        assertThat(expect(redeem(ana), 403).get("code").asText()).isEqualTo("EARLY_ACCESS_NOT_ELIGIBLE");
        configure("BRONZE", 1);
        expect(redeem(ana), 204);
        assertThat(expect(redeem(ana), 409).get("code").asText()).isEqualTo("EARLY_ACCESS_ALREADY_REDEEMED");
        assertThat(expect(redeem(user("Madrid")), 422).get("code").asText()).isEqualTo("EARLY_ACCESS_QUOTA_EXCEEDED");
    }

    private JsonNode passport() throws Exception {
        return expect(get("/api/v1/users/me/passport").with(fan(ana)), 200);
    }

    private void use(TicketUsedEvent used) {
        transaction.executeWithoutResult(status -> events.publishEvent(used));
    }

    private int stamps() {
        return jdbc.queryForObject("SELECT count(*) FROM passport_stamps WHERE user_id = ?", Integer.class, ana);
    }

    private void awaitStamps(int count) {
        await().atMost(Duration.ofSeconds(5)).until(() -> stamps() == count);
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder revoke(String stamp) {
        return post("/api/v1/passport/stamps/" + stamp + "/revoke").contentType("application/json").content("{\"reasonCode\": \"FRAUD\"}");
    }

    private void configure(String level, int quota) throws Exception {
        expect(put("/api/v1/events/" + event + "/early-access").with(promoter(PROMOTER)).contentType("application/json")
                .content("{\"enabled\": true, \"minLevel\": \"" + level + "\", \"quota\": " + quota + "}"), 204);
    }

    private org.springframework.test.web.servlet.RequestBuilder redeem(UUID who) {
        return post("/api/v1/events/" + event + "/early-access/redeem").with(fan(who));
    }
}
