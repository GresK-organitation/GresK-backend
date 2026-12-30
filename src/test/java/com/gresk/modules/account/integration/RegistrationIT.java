package com.gresk.modules.account.integration;

import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.ExternalServices;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El registro por HTTP: cuenta, perfil e imagen, o ninguna de las tres. */
class RegistrationIT extends AbstractIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("Un fan queda activo, con su perfil y su avatar")
    void fan() throws Exception {
        String email = email();

        UUID id = accountId(registerFan(email, "ROCK", image("avatar")).andExpect(status().isCreated()));

        assertThat(jdbc.queryForMap("SELECT email, status FROM accounts WHERE id = ?", id))
                .containsAllEntriesOf(Map.of("email", email, "status", "ACTIVE"));
        assertThat(jdbc.queryForMap("SELECT name, city, tier, loyalty_points, avatar_asset_id FROM users WHERE account_id = ?", id))
                .containsAllEntriesOf(Map.of("name", "Fan de prueba", "city", "Barcelona", "tier", "FREE",
                        "loyalty_points", 0, "avatar_asset_id", "test/asset"));
        assertThat(jdbc.queryForList("SELECT genre FROM user_genres WHERE user_id = ?", String.class, id)).containsExactly("ROCK");
        assertThat(jdbc.queryForList("SELECT role FROM account_roles WHERE account_id = ?", String.class, id)).containsExactly("USER");
    }

    @Test
    @DisplayName("Una promotora queda pendiente de aprobación, con su perfil")
    void promotora() throws Exception {
        String email = email();

        UUID id = accountId(registerPromoter(email).andExpect(status().isCreated()));

        assertThat(jdbc.queryForObject("SELECT status FROM accounts WHERE id = ?", String.class, id)).isEqualTo("PENDING");
        assertThat(jdbc.queryForMap("SELECT name, street, city, country, phone, website, logo_asset_id FROM promoters WHERE account_id = ?", id))
                .containsAllEntriesOf(Map.of("name", "Sala de prueba", "street", "Carrer Nou 1", "city", "Barcelona", "country", "España",
                        "phone", "600000000", "website", "https://sala.example", "logo_asset_id", "test/asset"));
    }

    @Test
    @DisplayName("Con un email ya registrado responde 409 y no sube la imagen")
    void emailRepetido() throws Exception {
        String email = email();
        registerFan(email, "ROCK").andExpect(status().isCreated());

        registerFan(email.toUpperCase(), "ROCK", image("avatar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_ALREADY_EXISTS"));

        ExternalServices.HTTP.verify(0, postRequestedFor(urlPathMatching("/cloudinary/.*/upload")));
    }

    @Test
    @DisplayName("Si el perfil no se puede crear, tampoco queda la cuenta")
    void perfilImposible() throws Exception {
        String email = email();

        registerFan(email, "GENERO_INVENTADO", image("avatar")).andExpect(status().isBadRequest());

        assertThat(accounts(email)).isZero();
    }

    @Test
    void checkEmail() throws Exception {
        String email = email();
        mvc.perform(get("/api/v1/auth/check-email").param("email", email))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(true));
        registerFan(email, "ROCK").andExpect(status().isCreated());
        mvc.perform(get("/api/v1/auth/check-email").param("email", email))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(false));
        mvc.perform(get("/api/v1/auth/check-email").param("email", "no-es-un-email"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_EMAIL"));
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private int accounts(String email) {
        return jdbc.queryForObject("SELECT count(*) FROM accounts WHERE email = ?", Integer.class, email);
    }

    private ResultActions registerFan(String email, String genre, MockMultipartFile... files) throws Exception {
        var request = multipart("/api/v1/auth/register/user").file(json("data", """
                {"email":"%s","password":"noches de sala pequeña","name":"Fan de prueba","city":"Barcelona","musicGenres":["%s"]}
                """.formatted(email, genre)));
        for (MockMultipartFile file : files) request.file(file);
        return mvc.perform(request);
    }

    private ResultActions registerPromoter(String email) throws Exception {
        return mvc.perform(multipart("/api/v1/auth/register/promoter").file(image("logo")).file(json("data", """
                {"email":"%s","password":"noches de sala pequeña","name":"Sala de prueba","street":"Carrer Nou 1","city":"Barcelona",
                 "country":"España","musicalGenres":["INDIE"],"phone":"600000000","website":"https://sala.example"}
                """.formatted(email))));
    }

    private static UUID accountId(ResultActions result) throws Exception {
        return UUID.fromString(JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.accountId"));
    }

    private static String email() {
        return "alta-" + UUID.randomUUID() + "@example.com";
    }
}
