package com.gresk.database;

import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.support.Callers;
import com.gresk.support.ExternalServices;
import com.gresk.support.SharedPostgres;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.MountableFile;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@code scripts/demo/reiniciar-demo.sh}, lanzado de verdad en su propia base: solo toca la que debe y la aplicación sabe leer lo que deja.
 * Si una migración cambia algo que usan los datos de la demo, falla aquí y no antes de una presentación.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})   // el esquema sin más datos que los de referencia
@Import(ExternalServices.class)
@MockitoBean(types = EmailSenderPort.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext   // nadie más usa este contexto: que suelte sus conexiones
class DemoSeedIT {

    private static final String DEMO = "it_demo";
    private static final String PASSWORD = "noches de sala pequeña";
    private static final UUID PROMOTER = id(1, 9001);
    private static final UUID FAN = id(1, 1);

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void demoDatabase(DynamicPropertyRegistry registry) {
        String url = SharedPostgres.createEmptyDatabase(DEMO);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", SharedPostgres.CONTAINER::getUsername);
        registry.add("spring.datasource.password", SharedPostgres.CONTAINER::getPassword);
        ExternalServices.registerUrls(registry);
    }

    @BeforeAll
    void seed() throws Exception {
        var postgres = SharedPostgres.CONTAINER;
        postgres.copyFileToContainer(MountableFile.forHostPath("scripts/demo", 0755), "/gresk/scripts/demo");
        postgres.copyFileToContainer(MountableFile.forHostPath("src/main/resources/db/migration"), "/gresk/src/main/resources/db/migration");
        postgres.copyFileToContainer(Transferable.of("""
                PGUSER='%s'
                DEMO_PROMOTER_EMAIL='promotora@example.com'
                DEMO_PROMOTER_PASSWORD='%s'
                DEMO_FAN_EMAIL='fan@example.com'
                DEMO_FAN_PASSWORD='%s'
                DEMO_ADMIN_EMAIL='admin@example.com'
                DEMO_ADMIN_PASSWORD='%s'
                """.formatted(postgres.getUsername(), PASSWORD, PASSWORD, PASSWORD)), "/gresk/.env.demo");

        assertThat(reset(DEMO).getStderr()).contains("no está marcada como demo");
        assertSucceeds(reset(DEMO, "--marcar"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"gresk_db", "gresk", "postgres", "demo; DROP TABLE accounts"})
    @DisplayName("No toca una base que no sea de demo, aunque se pida marcarla")
    void otrasBases(String database) throws Exception {
        ExecResult result = reset(database, "--marcar");

        assertThat(result.getExitCode()).isNotZero();
        assertThat(result.getStdout()).isEmpty();
    }

    @Test
    @DisplayName("Reiniciar borra lo que se hizo durante la presentación, y no se puede marcar una base que ya tiene cuentas")
    void reiniciar() throws Exception {
        String everything = "SELECT (SELECT count(*) FROM tickets) || '/' || (SELECT count(*) FROM reviews) || '/' || (SELECT count(*) FROM contracts)"
                + " || '/' || (SELECT count(*) FROM email_messages) || '/' || (SELECT count(*) FROM clause_templates)";
        String initial = jdbc.queryForObject(everything, String.class);
        jdbc.update("DELETE FROM review_likes");
        jdbc.update("DELETE FROM reviews");
        assertThat(jdbc.queryForObject(everything, String.class)).isNotEqualTo(initial);

        assertThat(reset(DEMO, "--marcar").getStderr()).contains("ya tiene cuentas");
        assertSucceeds(reset(DEMO));

        assertThat(jdbc.queryForObject(everything, String.class)).isEqualTo(initial);
    }

    @Test
    @DisplayName("Con las tres cuentas se entra")
    void cuentas() throws Exception {
        for (String who : new String[] {"promotora", "fan", "admin"}) {
            mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                    .content("{\"email\":\"%s@example.com\",\"password\":\"%s\"}".formatted(who, PASSWORD))).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("Trae lo que se va a enseñar: salas, promotoras, conciertos pasados y por venir, y un concierto que cuadra")
    void contenido() throws Exception {
        assertThat(count("venues")).isBetween(6, 8);
        assertThat(count("promoters p JOIN accounts a ON a.id = p.account_id WHERE a.status = 'ACTIVE'")).isEqualTo(3);
        assertThat(count("events WHERE event_date < now()")).isGreaterThanOrEqualTo(8);
        assertThat(count("events WHERE event_date > now()")).isGreaterThanOrEqualTo(8);
        assertThat(count("events e WHERE e.total_capacity - e.available_capacity <> (SELECT count(*) FROM tickets t WHERE t.event_id = e.id)")).isZero();
        assertThat(count("tickets WHERE purchased_at > now() OR used_at > now()")).isZero();
        assertThat(count("accounts WHERE email LIKE '%.demo'")).isZero();

        double costs = jdbc.queryForObject("SELECT settlement_actual_costs FROM shows WHERE id = ?", Double.class, id(23, 1));
        mvc.perform(get("/api/v1/shows/" + id(23, 1) + "/expenses").with(Callers.promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totals.actual").value(costs));
        mvc.perform(get("/api/v1/finance/events/" + id(20, 1) + "/pnl").with(Callers.promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.netRevenue").value(14840.0)).andExpect(jsonPath("$.invoicedIncome").value(2680.0))
                .andExpect(jsonPath("$.totalIncome").value(17520.0)).andExpect(jsonPath("$.closed").value(true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"promoters/me/dashboard", "shows", "expenses/summary", "riders", "contracts", "bookings?from=2026-01-01T00:00:00Z&to=2026-12-31T00:00:00Z", "suppliers", "promoters/me/emails", "logistics/tours", "logistics/crew-members",
            "logistics/tours/de300000-0081-4000-8000-000000000001/tour-book",
            "shows/de300000-0023-4000-8000-000000000001/overview", "contracts/de300000-0058-4000-8000-000000000001",
            "finance/events/de300000-0020-4000-8000-000000000001/pnl", "finance/settlements/de300000-0066-4000-8000-000000000001",
            "finance/installments/contracts/de300000-0058-4000-8000-000000000001", "events/de300000-0020-4000-8000-000000000010/quote",
            "promoters/me/emails/de300000-0080-4000-8000-000000000003"})
    @DisplayName("La promotora puede abrir sus pantallas")
    void promotora(String path) throws Exception {
        mvc.perform(get("/api/v1/" + path).with(Callers.promoter(PROMOTER))).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"users/me/dashboard", "users/me/tickets", "discovery/artists", "events/de300000-0020-4000-8000-000000000011"})
    @DisplayName("El fan puede abrir las suyas")
    void fan(String path) throws Exception {
        mvc.perform(get("/api/v1/" + path).with(Callers.fan(FAN))).andExpect(status().isOk());
    }

    private int count(String from) {
        return jdbc.queryForObject("SELECT count(*) FROM " + from, Integer.class);
    }

    private static void assertSucceeds(ExecResult result) {
        assertThat(result.getExitCode()).as(result.getStderr()).isZero();
        assertThat(result.getStdout()).contains("Hecho: 19 conciertos");
    }

    private static ExecResult reset(String... arguments) throws Exception {
        String[] command = new String[arguments.length + 1];
        command[0] = "/gresk/scripts/demo/reiniciar-demo.sh";
        System.arraycopy(arguments, 0, command, 1, arguments.length);
        return SharedPostgres.CONTAINER.execInContainer(command);
    }

    /** El mismo id que {@code pg_temp.id} en los datos de la demo. */
    private static UUID id(int type, int number) {
        return UUID.fromString("de300000-%04d-4000-8000-%012d".formatted(type, number));
    }
}
