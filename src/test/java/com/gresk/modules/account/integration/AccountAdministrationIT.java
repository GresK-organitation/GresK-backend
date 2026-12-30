package com.gresk.modules.account.integration;

import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Lo que hace un admin con las cuentas: aprobar, suspender, reactivar y listar. */
class AccountAdministrationIT extends AbstractIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("Aprobar, suspender y reactivar cambian el estado; repetirlo responde 409")
    void cicloDeVida() throws Exception {
        UUID id = account("PENDING");

        change("/api/v1/admin/account/" + id + "/approve").andExpect(status().isNoContent());
        assertThat(statusOf(id)).isEqualTo("ACTIVE");
        change("/api/v1/admin/account/" + id + "/approve")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("PROMOTER_ALREADY_ACTIVE"));

        change("/api/v1/admin/account/" + id + "/suspend").andExpect(status().isNoContent());
        assertThat(statusOf(id)).isEqualTo("SUSPENDED");
        change("/api/v1/admin/account/" + id + "/suspend")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ACCOUNT_ALREADY_SUSPENDED"));

        change("/api/v1/admin/promoter/" + id + "/active").andExpect(status().isNoContent());
        assertThat(statusOf(id)).isEqualTo("ACTIVE");
    }

    @Test
    void unaCuentaQueNoExisteResponde404() throws Exception {
        for (String path : new String[]{"account/%s/approve", "account/%s/suspend", "promoter/%s/active"}) {
            change("/api/v1/admin/" + path.formatted(UUID.randomUUID()))
                    .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
        }
    }

    @Test
    void sinSerAdminNoSePuede() throws Exception {
        UUID id = account("PENDING");
        mvc.perform(patch("/api/v1/admin/account/" + id + "/approve").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/users").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/promoters")).andExpect(status().isUnauthorized());
        assertThat(statusOf(id)).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("Los listados filtran por estado y ciudad y traen el estado de la cuenta")
    void listados() throws Exception {
        String city = "Ciudad " + UUID.randomUUID();
        UUID active = user(account("ACTIVE"), city);
        UUID suspended = user(account("SUSPENDED"), city);
        UUID promoter = promoter(account("PENDING"), city);

        mvc.perform(get("/api/v1/admin/users").param("city", city).param("status", "active").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$..id", contains(active.toString())))
                .andExpect(jsonPath("$..status", contains("ACTIVE")))
                .andExpect(jsonPath("$..name", contains("Fan")));
        mvc.perform(get("/api/v1/admin/users").param("city", city).param("status", "SUSPENDED").with(admin()))
                .andExpect(jsonPath("$..id", contains(suspended.toString())));
        mvc.perform(get("/api/v1/admin/promoters").param("city", city).param("status", "").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$..id", contains(promoter.toString())))
                .andExpect(jsonPath("$..city", contains(city)));
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private ResultActions change(String path) throws Exception {
        return mvc.perform(patch(path).with(admin()));
    }

    private String statusOf(UUID id) {
        return jdbc.queryForObject("SELECT status FROM accounts WHERE id = ?", String.class, id);
    }

    private UUID account(String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', ?)", id, id + "@example.com", status);
        jdbc.update("INSERT INTO account_roles (account_id, role) VALUES (?, 'USER')", id);
        return id;
    }

    private UUID user(UUID account, String city) {
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Fan', ?)", account, account, account + "@example.com", city);
        return account;
    }

    private UUID promoter(UUID account, String city) {
        jdbc.update("INSERT INTO promoters (id, account_id, email, name, street, city, country) VALUES (?, ?, ?, 'Sala', 'Carrer Nou 1', ?, 'España')",
                account, account, account + "@example.com", city);
        return account;
    }
}
