package com.gresk.modules.email.infrastructure.adapter.antivirus;

import com.gresk.shared.infrastructure.health.ExternalServiceHealthIndicator;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** El antivirus en {@code /actuator/health}, solo si está activado. */
@Configuration
@ConditionalOnProperty(prefix = "gresk.security.malware-scan", name = "provider", havingValue = "clamav")
class ClamAvHealthConfig {

    @Bean
    HealthIndicator antivirusHealthIndicator(ClamAvMalwareScanner scanner) {
        return new ExternalServiceHealthIndicator(scanner::ping);
    }
}
