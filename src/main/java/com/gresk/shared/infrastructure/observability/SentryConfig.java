package com.gresk.shared.infrastructure.observability;

import io.sentry.SentryOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Errores en Sentry, solo si hay {@code SENTRY_DSN}. Llega lo que se escribe en el log con nivel ERROR, que incluye todo lo que acaba en un 500; nada
 * se manda sin pasar por {@link SentryScrubber}. El resto de la configuración está en {@code sentry}, en {@code application.yml}.
 */
@Configuration
class SentryConfig {

    @Bean
    SentryOptions.BeforeSendCallback sentryScrubber() {
        return new SentryScrubber();
    }
}
