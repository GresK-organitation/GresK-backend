package com.gresk.modules.account.integration;

import com.gresk.modules.account.application.usecase.SuspendAccountService;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.domain.port.out.PasswordHasherPort;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.support.AbstractIntegrationTest;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La sesión completa por HTTP: entrar, renovar, repetir un token, salir y quedarse sin acceso. */
class AuthSessionIT extends AbstractIntegrationTest {

    private static final String PASSWORD = "noches de sala pequeña";
    private static final String COOKIE = "gresk_refresh";

    @Autowired private MockMvc mvc;
    @Autowired private AccountRepository accounts;
    @Autowired private PasswordHasherPort hasher;
    @Autowired private SuspendAccountService suspend;
    @Autowired private JdbcTemplate jdbc;

    // ── Entrar ────────────────────────────────────────────────────────────────

    @Test
    void entrarDevuelveElAccessTokenEnElCuerpoYElRefreshSoloEnLaCookie() throws Exception {
        Account account = account(AccountStatus.ACTIVE);

        MvcResult result = login(account, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(15 * 60 * 1000))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, allOf(containsString("HttpOnly"), containsString("Secure"),
                        containsString("SameSite=Lax"), containsString("Path=/api/v1/auth"), containsString("Max-Age=2592000"))))
                .andReturn();

        String refresh = refreshToken(result);
        assertThat(result.getResponse().getContentAsString()).doesNotContain(refresh);
        assertThat(storedHashes(account)).containsExactly(Secrets.sha256(refresh));
        mvc.perform(get("/api/v1/social/me/privacy").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken(result)))
                .andExpect(status().is(org.hamcrest.Matchers.not(401)));
    }

    @Test
    void contrasenaMalYEmailDesconocidoRespondenIgual() throws Exception {
        login(account(AccountStatus.ACTIVE), "otra contraseña cualquiera")
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        login("nadie-" + UUID.randomUUID() + "@example.com", PASSWORD)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void unaCuentaPendienteOSuspendidaNoEntraYSoloLoSabeQuienAciertaLaContrasena() throws Exception {
        Account pending = account(AccountStatus.PENDING);
        login(pending, PASSWORD).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCOUNT_PENDING_APPROVAL"));
        login(pending, "otra contraseña cualquiera").andExpect(status().isUnauthorized());
        login(account(AccountStatus.SUSPENDED), PASSWORD)
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCOUNT_SUSPENDED"));
        login(account(AccountStatus.DELETED), PASSWORD)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void alEntrarSeRefuerzaUnHashAntiguo() throws Exception {
        Account account = Account.registerFan(Email.of("fan-" + UUID.randomUUID() + "@example.com"),
                new BCryptPasswordEncoder(10).encode(PASSWORD));
        accounts.save(account);

        login(account, PASSWORD).andExpect(status().isOk());

        assertThat(accounts.findById(account.getId()).orElseThrow().getPasswordHash()).startsWith("$2a$12$");
        login(account, PASSWORD).andExpect(status().isOk());
    }

    @Test
    void alDecimoPrimerIntentoConElMismoEmailHayQueEsperar() throws Exception {
        String email = "nadie-" + UUID.randomUUID() + "@example.com";
        for (int i = 0; i < 10; i++) login(email, "x").andExpect(status().isUnauthorized());

        login(email.toUpperCase(), "x")
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
    }

    // ── Renovar ───────────────────────────────────────────────────────────────

    @Test
    void renovarCambiaElRefreshTokenYDaOtroAccessToken() throws Exception {
        MvcResult login = login(account(AccountStatus.ACTIVE), PASSWORD).andReturn();

        MvcResult refreshed = refresh(refreshToken(login)).andExpect(status().isOk()).andReturn();

        assertThat(refreshToken(refreshed)).isNotEqualTo(refreshToken(login));
        assertThat(accessToken(refreshed)).isNotEqualTo(accessToken(login));
        refresh(refreshToken(refreshed)).andExpect(status().isOk());
    }

    @Test
    void repetirUnTokenYaUsadoCierraEsaSesionPeroNoLasDeOtrosDispositivos() throws Exception {
        Account account = account(AccountStatus.ACTIVE);
        String stolen = refreshToken(login(account, PASSWORD).andReturn());
        String otherDevice = refreshToken(login(account, PASSWORD).andReturn());
        String current = refreshToken(refresh(stolen).andReturn());

        refresh(stolen).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));

        refresh(current).andExpect(status().isUnauthorized());
        refresh(otherDevice).andExpect(status().isOk());
    }

    @Test
    void deVariosUsosALaVezDelMismoTokenSoloValeUno() throws Exception {
        String token = refreshToken(login(account(AccountStatus.ACTIVE), PASSWORD).andReturn());
        CountDownLatch start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(4)) {
            var calls = IntStream.range(0, 4).<Future<Integer>>mapToObj(i -> pool.submit(() -> {
                start.await();
                return refresh(token).andReturn().getResponse().getStatus();
            })).toList();
            start.countDown();

            int ok = 0;
            for (Future<Integer> call : calls) if (call.get() == 200) ok++;
            assertThat(ok).isEqualTo(1);
        }
    }

    @Test
    void sinCookieConUnaInventadaOCaducadaNoSeRenueva() throws Exception {
        mvc.perform(post("/api/v1/auth/refresh")).andExpect(status().isUnauthorized());
        refresh("inventado").andExpect(status().isUnauthorized());

        Account account = account(AccountStatus.ACTIVE);
        String token = refreshToken(login(account, PASSWORD).andReturn());
        jdbc.update("UPDATE refresh_tokens SET expires_at = ? WHERE account_id = ?",
                java.sql.Timestamp.from(Instant.now().minusSeconds(1)), account.getId().value());
        refresh(token).andExpect(status().isUnauthorized());
    }

    @Test
    void alSuspenderUnaCuentaSusSesionesDejanDeRenovarse() throws Exception {
        Account account = account(AccountStatus.ACTIVE);
        String token = refreshToken(login(account, PASSWORD).andReturn());

        suspend.execute(account.getId().value());

        refresh(token).andExpect(status().isUnauthorized());
    }

    // ── Salir ─────────────────────────────────────────────────────────────────

    @Test
    void cerrarSesionRevocaLaFamiliaYBorraLaCookie() throws Exception {
        String first = refreshToken(login(account(AccountStatus.ACTIVE), PASSWORD).andReturn());
        String current = refreshToken(refresh(first).andReturn());

        mvc.perform(post("/api/v1/auth/logout").cookie(new Cookie(COOKIE, current)))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));

        refresh(current).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/logout")).andExpect(status().isNoContent());
    }

    @Test
    void cerrarTodasLasSesionesPideElAccessTokenYLasCierraTodas() throws Exception {
        Account account = account(AccountStatus.ACTIVE);
        MvcResult one = login(account, PASSWORD).andReturn();
        MvcResult two = login(account, PASSWORD).andReturn();
        mvc.perform(post("/api/v1/auth/logout-all")).andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/auth/logout-all").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken(one)))
                .andExpect(status().isNoContent());

        refresh(refreshToken(one)).andExpect(status().isUnauthorized());
        refresh(refreshToken(two)).andExpect(status().isUnauthorized());
    }

    // ── Registro ──────────────────────────────────────────────────────────────

    @Test
    void elRegistroRechazaContrasenasCortasYComunes() throws Exception {
        register("corta123").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("PASSWORD_TOO_SHORT"));
        register("Barcelona2026!").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("PASSWORD_TOO_COMMON"));
        register(PASSWORD).andExpect(status().isCreated());
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private Account account(AccountStatus status) {
        Account account = Account.reconstitute(AccountId.generate(), Email.of("fan-" + UUID.randomUUID() + "@example.com"),
                hasher.hash(PASSWORD), Set.of(Role.USER), status, Instant.now());
        accounts.save(account);
        return account;
    }

    private ResultActions login(Account account, String password) throws Exception {
        return login(account.getEmail().value(), password);
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }

    private ResultActions refresh(String token) throws Exception {
        return mvc.perform(post("/api/v1/auth/refresh").cookie(new Cookie(COOKIE, token)));
    }

    private ResultActions register(String password) throws Exception {
        String data = """
                {"email":"nuevo-%s@example.com","password":"%s","name":"Fan de prueba","city":"Barcelona","musicGenres":["ROCK"]}
                """.formatted(UUID.randomUUID(), password);
        return mvc.perform(multipart("/api/v1/auth/register/user")
                .file(new MockMultipartFile("data", "", "application/json", data.getBytes(java.nio.charset.StandardCharsets.UTF_8))));
    }

    private Iterable<String> storedHashes(Account account) {
        return jdbc.queryForList("SELECT token_hash FROM refresh_tokens WHERE account_id = ?", String.class, account.getId().value());
    }

    private static String refreshToken(MvcResult result) {
        return result.getResponse().getCookie(COOKIE).getValue();
    }

    private static String accessToken(MvcResult result) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}
