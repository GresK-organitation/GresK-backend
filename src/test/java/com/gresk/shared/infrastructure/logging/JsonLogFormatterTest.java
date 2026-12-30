package com.gresk.shared.infrastructure.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.shared.infrastructure.web.TraceId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

class JsonLogFormatterTest {

    private static final String ACCOUNT = "7c9e6679-7425-40de-944b-e07fc1f90ae7";

    private final JsonLogFormatter formatter = new JsonLogFormatter();

    @AfterEach
    void clear() {
        MDC.clear();
    }

    @Test
    void unaLineaLlevaTrazaModuloYUsuarioSinDecirQuienEs() throws Exception {
        MDC.put(TraceId.MDC_KEY, "abc123");
        LogContext.setUser(ACCOUNT);

        String line = format("com.gresk.modules.ticket.application.usecase.PurchaseTicketService", "Entrada \"{}\" vendida", null, "42");

        assertThat(line).endsWith("\n").doesNotContain(ACCOUNT);
        assertThat(line.strip()).doesNotContain("\n");
        JsonNode json = new ObjectMapper().readTree(line);
        assertThat(json.get("traceId").asText()).isEqualTo("abc123");
        assertThat(json.get("module").asText()).isEqualTo("ticket");
        assertThat(json.get("user").asText()).isEqualTo("6316e01c9e1d33de").hasSize(16);
        assertThat(json.get("level").asText()).isEqualTo("INFO");
        assertThat(json.get("message").asText()).isEqualTo("Entrada \"42\" vendida");
        assertThat(json.has("timestamp")).isTrue();
        assertThat(json.has("error")).isFalse();
    }

    @Test
    void tapaLosDatosSensiblesEnElMensajeYEnLaTraza() throws Exception {
        String line = format("com.gresk.shared.infrastructure.mail.SmtpSystemEmailAdapter", "Aviso para {}",
                new IllegalStateException("550 laura@example.com no existe"), "laura@example.com");

        assertThat(line).doesNotContain("laura@");
        JsonNode json = new ObjectMapper().readTree(line);
        assertThat(json.get("message").asText()).isEqualTo("Aviso para l***@example.com");
        assertThat(json.get("error").asText()).isEqualTo("java.lang.IllegalStateException");
        assertThat(json.get("stackTrace").asText()).contains("l***@example.com", "JsonLogFormatterTest");
        assertThat(json.has("user")).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"com.gresk.modules.email.infrastructure.event.Listener, email", "com.gresk.shared.infrastructure.web.TraceId, shared",
            "org.hibernate.SQL,", "com.gresk.GreskBackendApplication,"})
    void elModuloSaleDelPaquete(String logger, String expected) {
        assertThat(JsonLogFormatter.module(logger)).isEqualTo(expected);
    }

    private String format(String logger, String message, Throwable error, Object... args) {
        LoggerContext context = new LoggerContext();
        LoggingEvent event = new LoggingEvent(null, context.getLogger(logger), Level.INFO, message, error, args);
        event.setMDCPropertyMap(MDC.getCopyOfContextMap() == null ? java.util.Map.of() : MDC.getCopyOfContextMap());
        return formatter.format(event);
    }
}
