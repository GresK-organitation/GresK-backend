package com.gresk.shared.infrastructure.observability;

import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.modules.account.application.port.in.RegisterUserAccountUseCase;
import com.gresk.modules.email.application.port.in.ProcessEmailUseCase;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.Callers;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Quién puede leer las métricas, que las de negocio cuentan y que un tercero caído no da un 503. */
@AutoConfigureObservability(tracing = false)   // sin esto, los tests no publican en Prometheus
@TestPropertySource(properties = "gresk.metrics.token=" + ObservabilityIT.TOKEN)
class ObservabilityIT extends AbstractIntegrationTest {

    static final String TOKEN = "un-token-de-prueba-de-treinta-y-dos-o-mas";
    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private RegisterUserAccountUseCase registerFan;
    @Autowired private ProcessEmailUseCase processEmail;

    @Test
    @DisplayName("El token de las métricas abre las métricas y nada más")
    void elToken() throws Exception {
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/prometheus").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN + "x")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/prometheus").with(Callers.promoter(PROMOTER))).andExpect(status().isForbidden());

        mvc.perform(get("/actuator/prometheus").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)).andExpect(status().isOk());
        mvc.perform(get("/actuator/prometheus").with(Callers.admin())).andExpect(status().isOk());

        mvc.perform(get("/actuator/metrics").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me/tickets").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Un registro, una venta y un escaneo suman; lo que falla no")
    void negocio() throws Exception {
        double fans = metric("gresk_accounts_registered_total", "tipo=\"fan\"");
        double sold = metric("gresk_tickets_sold_total", "");
        double scanned = metric("gresk_tickets_scanned_total", "");

        UUID fan = registerFan.execute(new RegisterUserAccountCommand(UUID.randomUUID() + "@example.com", "noches de sala pequeña",
                "Fan de prueba", null, "Barcelona", java.util.Set.of(), null)).value();
        UUID event = event();
        String ticket = JsonPath.read(mvc.perform(post("/api/v1/tickets").with(Callers.fan(fan)).contentType("application/json")
                        .content("{\"eventId\":\"" + event + "\"}")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/v1/tickets").with(Callers.fan(fan)).contentType("application/json")
                .content("{\"eventId\":\"" + event + "\"}")).andExpect(status().isConflict());
        mvc.perform(post("/api/v1/tickets/" + ticket + "/scan").with(Callers.promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/tickets/" + ticket + "/scan").with(Callers.promoter(PROMOTER))).andExpect(status().isConflict());
        assertThatThrownBy(() -> processEmail.execute(UUID.randomUUID())).isInstanceOf(EmailMessageNotFoundException.class);

        assertThat(metric("gresk_accounts_registered_total", "tipo=\"fan\"")).isEqualTo(fans + 1);
        assertThat(metric("gresk_tickets_sold_total", "")).isEqualTo(sold + 1);
        assertThat(metric("gresk_tickets_scanned_total", "")).isEqualTo(scanned + 1);
        assertThat(metric("gresk_usecase_seconds_count", "PurchaseTicketService\",exception=\"none\"")).isPositive();
    }

    @Test
    @DisplayName("Con el almacenamiento caído, la salud sale degradada, no caída, y la aplicación sigue viva")
    void salud() throws Exception {
        mvc.perform(get("/actuator/health").with(Callers.admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEGRADED"))
                .andExpect(jsonPath("$.components.db.status").value("UP"))
                .andExpect(jsonPath("$.components.storage.status").value("DEGRADED"))
                .andExpect(jsonPath("$.components.externalApis.details.claudeApi").exists());
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk()).andExpect(jsonPath("$.components").doesNotExist());
    }

    /** El valor de la primera serie con ese nombre y esa etiqueta; 0 si aún no existe. */
    private double metric(String name, String label) throws Exception {
        return mvc.perform(get("/actuator/prometheus").with(Callers.admin())).andReturn().getResponse().getContentAsString().lines()
                .filter(line -> line.startsWith(name + "{") && line.contains(label))
                .mapToDouble(line -> Double.parseDouble(line.substring(line.lastIndexOf(' ') + 1))).findFirst().orElse(0);
    }

    private UUID event() {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', now() + interval '3 hours', 20, 'EUR', 10, 10)""", id, PROMOTER);
        return id;
    }
}
