package com.gresk.modules.tastemaker.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.port.in.AttributePurchaseUseCase;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Creadores de punta a punta: invitarlos, recomendar, seguirlos y atribuirles las compras que traen. */
class TastemakerIT extends CommunityIntegrationTest {

    private static final String TASTEMAKERS = "/api/v1/tastemakers";
    private static final String RECOMMENDATIONS = TASTEMAKERS + "/recommendations";

    @Autowired private ApplicationEventPublisher events;
    @Autowired private TransactionTemplate transaction;
    @Autowired private AttributePurchaseUseCase attributePurchase;

    private UUID creator;
    private UUID follower;
    private UUID event;
    private String tastemaker;

    @BeforeEach
    void creador() throws Exception {
        creator = user("Madrid");
        follower = user("Madrid");
        event = event(artist("Mourn"), Instant.now().plus(Duration.ofDays(9)), 41.9, 2.8);
        tastemaker = invite(creator);
    }

    @Test
    @DisplayName("Una cuenta solo puede tener un perfil de creador, y solo lo da un administrador")
    void invitar() throws Exception {
        assertThat(expect(invitation(creator).with(admin()), 409).get("code").asText()).isEqualTo("DUPLICATE_TASTEMAKER");
        expect(invitation(follower).with(fan(creator)), 403);
        assertThat(expect(get("/api/v1/users/me/tastemaker-profile").with(fan(creator)), 200).get("id").asText()).isEqualTo(tastemaker);
        expect(get("/api/v1/users/me/tastemaker-profile").with(fan(follower)), 404);
        assertThat(expect(get(TASTEMAKERS).param("size", "100").with(admin()), 200).toString()).contains(tastemaker);
    }

    @Test
    @DisplayName("Una recomendación nace en borrador, llega a quien sigue al creador al publicarse y desaparece al retirarla")
    void recomendar() throws Exception {
        expect(post(TASTEMAKERS + "/" + tastemaker + "/follow").with(fan(follower)), 204);
        expect(post(TASTEMAKERS + "/" + tastemaker + "/follow").with(fan(follower)), 204);
        assertThat(expect(get("/api/v1/users/me/followed-tastemakers").with(fan(follower)), 200).toString()).contains(tastemaker);

        String id = draft();
        assertThat(feed()).doesNotContain(id);
        assertThat(expect(get(TASTEMAKERS + "/" + tastemaker + "/recommendations/manage").with(fan(creator)), 200).toString()).contains(id);

        JsonNode published = expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 200);
        assertThat(published.get("status").asText()).isEqualTo("PUBLISHED");
        assertThat(published.get("conflictOfInterest").asBoolean()).isFalse();
        assertThat(feed()).contains(id);
        assertThat(expect(get(TASTEMAKERS + "/" + tastemaker + "/recommendations").with(fan(follower)), 200).toString()).contains(id);
        expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 422);

        expect(post(RECOMMENDATIONS + "/" + id + "/retract").with(fan(creator)), 200);
        assertThat(feed()).doesNotContain(id);
        expect(delete(TASTEMAKERS + "/" + tastemaker + "/follow").with(fan(follower)), 204);
        assertThat(expect(get("/api/v1/users/me/followed-tastemakers").with(fan(follower)), 200).toString()).doesNotContain(tastemaker);
    }

    @Test
    void aUnPerfilRevocadoNoSeLeSigueNiPuedeRecomendar() throws Exception {
        expect(post(TASTEMAKERS + "/" + tastemaker + "/revoke").with(admin()), 204);
        expect(post(TASTEMAKERS + "/" + tastemaker + "/revoke").with(admin()), 422);
        assertThat(expect(post(TASTEMAKERS + "/" + tastemaker + "/follow").with(fan(follower)), 403).get("code").asText())
                .isEqualTo("TASTEMAKER_FORBIDDEN");
        expect(recommendation().with(fan(creator)), 403);
    }

    @Test
    @DisplayName("Al retirar a un creador, lo que publicó deja de verse; él todavía lo encuentra en su gestión")
    void loDeUnCreadorRetiradoNoSeVe() throws Exception {
        expect(post(TASTEMAKERS + "/" + tastemaker + "/follow").with(fan(follower)), 204);
        String id = draft();
        expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 200);
        assertThat(feed()).contains(id);

        expect(post(TASTEMAKERS + "/" + tastemaker + "/revoke").with(admin()), 204);
        assertThat(feed()).doesNotContain(id);
        assertThat(expect(get(TASTEMAKERS + "/" + tastemaker + "/recommendations").with(fan(follower)), 200).toString()).doesNotContain(id);
        expect(get(RECOMMENDATIONS + "/" + id).with(fan(follower)), 404);
        assertThat(expect(get(TASTEMAKERS + "/" + tastemaker + "/recommendations/manage").with(fan(creator)), 200).toString()).contains(id);
    }

    @Test
    @DisplayName("Los borradores, las retiradas y la gestión de otro creador responden como si no existieran")
    void loAjenoNoSeVe() throws Exception {
        String id = draft();
        expect(get(RECOMMENDATIONS + "/" + id).with(fan(creator)), 200);
        assertThat(expect(get(RECOMMENDATIONS + "/" + id).with(fan(follower)), 404).get("code").asText()).isEqualTo("RECOMMENDATION_NOT_FOUND");
        expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(follower)), 404);
        expect(get(TASTEMAKERS + "/" + tastemaker + "/recommendations/manage").with(fan(follower)), 404);
        assertThat(expect(invitation(UUID.randomUUID()).with(admin()), 404).get("code").asText()).isEqualTo("ACCOUNT_NOT_FOUND");

        expect(post(TASTEMAKERS + "/" + tastemaker + "/revoke").with(admin()), 204);
        assertThat(expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 403).get("code").asText())
                .isEqualTo("TASTEMAKER_FORBIDDEN");
    }

    @Test
    @DisplayName("Aunque la misma compra llegue muchas veces a la vez, se atribuye una")
    void atribucionALaVez() throws Exception {
        String id = draft();
        expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 200);
        AttributePurchaseCommand purchase = new AttributePurchaseCommand(UUID.fromString(id), UUID.randomUUID(), follower, event);

        Concurrently.run(Collections.nCopies(6, () -> {
            attributePurchase.execute(purchase);
            return true;
        }));

        assertThat(attributions(purchase.ticketId())).isEqualTo(1);
    }

    @Test
    @DisplayName("La compra que trae una recomendación se atribuye una sola vez, aunque el evento llegue repetido")
    void atribucion() throws Exception {
        String id = draft();
        UUID ticket = UUID.randomUUID();
        publish(new TicketPurchasedEvent(ticket, follower, event, UUID.fromString(id)));
        expect(post(RECOMMENDATIONS + "/" + id + "/publish").with(fan(creator)), 200);
        TicketPurchasedEvent purchase = new TicketPurchasedEvent(UUID.randomUUID(), follower, event, UUID.fromString(id));
        publish(purchase);
        publish(purchase);

        await().atMost(Duration.ofSeconds(5)).until(() -> attributions(purchase.ticketId()) == 1);
        await().during(Duration.ofMillis(500)).atMost(Duration.ofSeconds(5)).until(() -> attributions(purchase.ticketId()) == 1);
        assertThat(attributions(ticket)).as("la recomendación aún no estaba publicada").isZero();
    }

    private void publish(TicketPurchasedEvent purchase) {
        transaction.executeWithoutResult(status -> events.publishEvent(purchase));
        await().during(Duration.ofMillis(200)).until(() -> true);
    }

    private int attributions(UUID ticket) {
        return jdbc.queryForObject("SELECT count(*) FROM recommendation_attributions WHERE ticket_id = ?", Integer.class, ticket);
    }

    private static MockHttpServletRequestBuilder invitation(UUID account) {
        return post(TASTEMAKERS).contentType("application/json")
                .content("{\"accountId\": \"" + account + "\", \"type\": \"JOURNALIST\", \"displayName\": \"Radio Uno\"}");
    }

    private String invite(UUID account) throws Exception {
        return expect(invitation(account).with(admin()), 201).get("id").asText();
    }

    private MockHttpServletRequestBuilder recommendation() {
        return post(RECOMMENDATIONS).contentType("application/json")
                .content("{\"targetType\": \"EVENT\", \"targetId\": \"" + event + "\", \"note\": \"Id\", \"sponsored\": false}");
    }

    private String draft() throws Exception {
        return expect(recommendation().with(fan(creator)), 201).get("id").asText();
    }

    private String feed() throws Exception {
        return expect(get("/api/v1/users/me/tastemaker-feed").with(fan(follower)), 200).toString();
    }
}
