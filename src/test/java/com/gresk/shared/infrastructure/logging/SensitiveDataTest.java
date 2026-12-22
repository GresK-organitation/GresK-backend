package com.gresk.shared.infrastructure.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveDataTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Enviado a laura.sala+demo@example.com.             | Enviado a l***@example.com.",
            "(a@b.es, otra@sub.example.org)                     | (a***@b.es, o***@sub.example.org)",
            "Authorization: Bearer abc.def-ghi_123              | Authorization: Bearer ***",
            "token eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ4In0.firma   | token ***",
            "GET /api/v1/contracts/public/Zx81aaaaBBBBcccc      | GET /api/v1/contracts/public/***",
            "GET /api/v1/public/epk/Zx81aaaaBBBBcccc            | GET /api/v1/public/epk/***"})
    void tapaEmailsTokensYEnlaces(String text, String expected) {
        assertThat(SensitiveData.mask(text)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Show 42 confirmado", "com.gresk.Foo@1a2b3c", "GET /api/v1/events/last-minute", ""})
    void dejaIgualLoDemas(String text) {
        assertThat(SensitiveData.mask(text)).isEqualTo(text);
    }

    @Test
    void elConversorTapaTambienLosArgumentos() {
        var logger = new LoggerContext().getLogger("test");
        var event = new LoggingEvent(null, logger, Level.INFO, "Aviso para {}", null, new Object[]{"laura@example.com"});

        assertThat(new MaskingMessageConverter().convert(event)).isEqualTo("Aviso para l***@example.com");
    }

    @Test
    void yLaTrazaDeUnaExcepcion() {
        var logger = new LoggerContext().getLogger("test");
        var event = new LoggingEvent(null, logger, Level.ERROR, "Fallo",
                new IllegalStateException("550 laura@example.com no existe"), null);
        var converter = new MaskingThrowableConverter();
        converter.start();

        assertThat(converter.convert(event)).contains("l***@example.com").doesNotContain("laura@");
    }
}
