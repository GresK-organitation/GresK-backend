package com.gresk.modules.social.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Seguir, pedir permiso y esconder la cuenta, de la petición HTTP a la base de datos. */
class SocialGraphIT extends CommunityIntegrationTest {

    private static final String USERS = "/api/v1/users/";

    private UUID ana;
    private UUID berta;

    @BeforeEach
    void personas() {
        ana = user("Madrid");
        berta = user("Madrid");
    }

    @Test
    @DisplayName("Seguir una cuenta pública es inmediato, y repetirlo no cambia nada")
    void cuentaPublica() throws Exception {
        assertThat(follow(ana, berta)).isEqualTo("FOLLOWING");
        assertThat(follow(ana, berta)).isEqualTo("ALREADY_FOLLOWING");

        JsonNode seenByAna = stats(ana, berta);
        assertThat(seenByAna.get("followersCount").asInt()).isEqualTo(1);
        assertThat(seenByAna.get("viewerIsFollowing").asBoolean()).isTrue();
        assertThat(stats(berta, ana).get("targetFollowsViewer").asBoolean()).isTrue();
        assertThat(expect(get(USERS + berta + "/followers").with(fan(ana)), 200).toString()).contains(ana.toString());
        assertThat(expect(get(USERS + ana + "/following").with(fan(berta)), 200).toString()).contains(berta.toString());

        expect(delete(USERS + berta + "/follow").with(fan(ana)), 204);
        expect(delete(USERS + berta + "/follow").with(fan(ana)), 204);
        assertThat(stats(ana, berta).get("followersCount").asInt()).isZero();
    }

    @Test
    @DisplayName("Seguir una cuenta privada deja una solicitud, que se acepta, se rechaza o se retira")
    void cuentaPrivada() throws Exception {
        privacy(berta, true);
        assertThat(follow(ana, berta)).isEqualTo("REQUEST_PENDING");
        assertThat(follow(ana, berta)).isEqualTo("ALREADY_PENDING");
        assertThat(stats(ana, berta).get("viewerHasPendingRequest").asBoolean()).isTrue();
        assertThat(requests(berta)).contains(ana.toString());

        expect(answer(ana, "reject").with(fan(berta)), 204);
        assertThat(expect(answer(ana, "accept").with(fan(berta)), 404).get("code").asText()).isEqualTo("FOLLOW_REQUEST_NOT_FOUND");
        assertThat(follow(ana, berta)).isEqualTo("REQUEST_PENDING");
        expect(delete(USERS + berta + "/follow").with(fan(ana)), 204);
        assertThat(requests(berta)).doesNotContain(ana.toString());

        follow(ana, berta);
        expect(answer(ana, "accept").with(fan(berta)), 204);
        assertThat(stats(ana, berta).get("viewerIsFollowing").asBoolean()).isTrue();
        expect(delete(USERS + berta + "/follow").with(fan(ana)), 204);
        assertThat(follow(ana, berta)).as("tras dejar de seguir hay que volver a pedir permiso").isEqualTo("REQUEST_PENDING");
    }

    @Test
    @DisplayName("Una cuenta privada solo enseña a quién sigue y quién la sigue a sus seguidores y a sí misma")
    void listasDeUnaCuentaPrivada() throws Exception {
        UUID carla = user("Madrid");
        follow(carla, berta);
        follow(berta, ana);
        privacy(berta, true);

        for (String list : new String[] {"/followers", "/following"}) {
            assertThat(expect(get(USERS + berta + list).with(fan(ana)), 403).get("code").asText()).isEqualTo("PRIVATE_ACCOUNT");
            expect(get(USERS + berta + list).with(fan(carla)), 200);
            expect(get(USERS + berta + list).with(fan(berta)), 200);
        }
        privacy(berta, false);
        expect(get(USERS + berta + "/followers").with(fan(ana)), 200);
    }

    @Test
    void noSePuedeSeguirAUnoMismoNiAQuienNoExiste() throws Exception {
        assertThat(expect(post(USERS + ana + "/follow").with(fan(ana)), 400).get("code").asText()).isEqualTo("CANNOT_FOLLOW_SELF");
        assertThat(expect(post(USERS + UUID.randomUUID() + "/follow").with(fan(ana)), 404).get("code").asText()).isEqualTo("USER_NOT_FOUND");
    }

    @Test
    @DisplayName("El buscador dice si la cuenta es privada y qué relación tengo con ella, y no me incluye")
    void buscador() throws Exception {
        String name = "Zoe " + UUID.randomUUID();
        jdbc.update("UPDATE users SET name = ? WHERE id IN (?, ?)", name, ana, berta);
        privacy(berta, true);
        follow(ana, berta);

        JsonNode found = expect(get(USERS + "search").param("q", name).with(fan(ana)), 200);
        assertThat(found.toString()).contains(berta.toString()).doesNotContain(ana.toString());
        assertThat(found.findValue("isPrivate").asBoolean()).isTrue();
        assertThat(found.findValue("viewerHasPendingRequest").asBoolean()).isTrue();
        assertThat(found.findValue("viewerIsFollowing").asBoolean()).isFalse();
    }

    private String follow(UUID who, UUID target) throws Exception {
        return expect(post(USERS + target + "/follow").with(fan(who)), 200).get("status").asText();
    }

    private void privacy(UUID who, boolean isPrivate) throws Exception {
        expect(put(USERS + "me/privacy").with(fan(who)).contentType("application/json").content("{\"isPrivate\": " + isPrivate + "}"), 204);
    }

    private JsonNode stats(UUID viewer, UUID target) throws Exception {
        return expect(get(USERS + target + "/follow-stats").with(fan(viewer)), 200);
    }

    private String requests(UUID who) throws Exception {
        return expect(get(USERS + "me/follow-requests").with(fan(who)), 200).toString();
    }

    private static MockHttpServletRequestBuilder answer(UUID requester, String answer) {
        return post(USERS + requester + "/follow-requests/" + answer);
    }
}
