package com.gresk.shared.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Idioma de los textos de la API. Hoy solo español. Para añadir catalán o inglés: traducir
 * {@code messages_ca.properties} o {@code messages_en.properties} y sumar el idioma a {@code gresk.i18n.locales}.
 */
@Configuration
public class I18nConfig {

    static final Locale DEFAULT_LOCALE = Locale.of("es");

    @Bean
    public static MessageSource messageSource() {
        var source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        source.setDefaultLocale(DEFAULT_LOCALE);
        return source;
    }

    @Bean
    LocaleResolver localeResolver(@Value("${gresk.i18n.locales:es}") List<Locale> locales) {
        var resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(locales);
        resolver.setDefaultLocale(DEFAULT_LOCALE);
        return resolver;
    }
}
