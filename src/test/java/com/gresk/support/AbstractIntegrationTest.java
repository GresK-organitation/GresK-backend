package com.gresk.support;

import com.gresk.modules.agenda.infrastructure.google.GoogleCalendarEventSyncAdapter;
import com.gresk.modules.agenda.infrastructure.google.GoogleCalendarOAuthAdapter;
import com.gresk.modules.agenda.infrastructure.outlook.OutlookGraphEventSyncAdapter;
import com.gresk.modules.agenda.infrastructure.outlook.OutlookOAuthAdapter;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.infrastructure.gmail.GmailApiAdapter;
import com.gresk.modules.tendencias.chronicle.application.port.out.FeedFetcherPort;
import com.gresk.modules.venue.domain.port.out.VenueGeocodingPort;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base de los tests de integración ({@code *IT}): contexto completo, perfil {@code test} y el
 * PostgreSQL compartido con todas las migraciones Flyway aplicadas sobre una base vacía.
 *
 * <p>Los servicios externos son dobles: {@link ExternalServices} (WireMock y GreenMail) para los que
 * tienen URL configurable y mocks de Mockito para los que la llevan fija en el código (Gmail, Google
 * Calendar, Outlook, Google Places y los feeds RSS). Una subclase puede inyectarlos con
 * {@code @Autowired} para programarlos. Los jobs {@code @Scheduled} están desactivados.
 *
 * <p>La base de datos se comparte entre clases y no se vacía: cada test crea sus datos y no da por
 * hecho que las tablas estén vacías. Requiere Docker en marcha.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ExternalServices.class)
@MockitoBean(types = {
        EmailSenderPort.class,
        GmailApiAdapter.class,
        GoogleCalendarOAuthAdapter.class,
        GoogleCalendarEventSyncAdapter.class,
        OutlookOAuthAdapter.class,
        OutlookGraphEventSyncAdapter.class,
        VenueGeocodingPort.class,
        FeedFetcherPort.class
})
public abstract class AbstractIntegrationTest {

    @ServiceConnection
    protected static final PostgreSQLContainer<?> POSTGRES = SharedPostgres.CONTAINER;

    @DynamicPropertySource
    static void externalServices(DynamicPropertyRegistry registry) {
        ExternalServices.registerUrls(registry);
    }

    @BeforeEach
    void resetExternalServices() {
        ExternalServices.reset();
    }
}
