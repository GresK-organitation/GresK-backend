package com.gresk.shared.infrastructure.health;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.gresk.shared.infrastructure.storage.S3FileStorageAdapter;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/** Los servicios de terceros que se ven en {@code /actuator/health}. El antivirus lo añade el módulo {@code email}, que es quien lo usa. */
@Configuration
class HealthConfig {

    private static final int TIMEOUT_SECONDS = 5;

    /** Contratos firmados, facturas y adjuntos. */
    @Bean
    HealthIndicator storageHealthIndicator(S3FileStorageAdapter storage) {
        return new ExternalServiceHealthIndicator(storage::ping);
    }

    /** Fotos, carteles y vídeos. */
    @Bean
    HealthIndicator cloudinaryHealthIndicator(Cloudinary cloudinary) {
        return new ExternalServiceHealthIndicator(() -> cloudinary.api().ping(ObjectUtils.asMap("timeout", TIMEOUT_SECONDS)));
    }

    /** Sustituye al de Spring Boot, que daba 503 si el servidor de correo no respondía. Sin contraseña no se manda correo: no hay nada que mirar. */
    @Bean
    HealthIndicator smtpHealthIndicator(JavaMailSenderImpl mail, @Value("${spring.mail.password:}") String password) {
        return password.isBlank()
                ? () -> Health.unknown().withDetail("motivo", "sin configurar").build()
                : new ExternalServiceHealthIndicator(mail::testConnection);
    }

    @Bean
    HealthIndicator externalApisHealthIndicator(CircuitBreakerRegistry registry) {
        return new CircuitBreakersHealthIndicator(registry);
    }
}
