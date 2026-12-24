package com.gresk.shared.infrastructure.config;

import com.gresk.shared.infrastructure.web.TraceId;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.task.ThreadPoolTaskSchedulerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;

/**
 * Activa el subsistema de tareas programadas de Spring.
 * Sin esta anotación, @Scheduled es ignorado silenciosamente en toda la aplicación.
 *
 * Separado de GreskBackendApplication para mantener SRP:
 * la clase principal solo arranca el contexto; la configuración
 * de scheduling es una responsabilidad de infraestructura independiente.
 */
@Configuration
public class SchedulingConfig {

    /**
     * Los jobs se apagan con {@code gresk.scheduling.enabled=false} (perfil test). El bloqueo envuelve a
     * la transacción: si se soltara antes del commit, otra instancia repetiría el trabajo.
     */
    @Configuration
    @EnableScheduling
    @EnableSchedulerLock(defaultLockAtMostFor = "PT10M", order = Ordered.LOWEST_PRECEDENCE - 100)
    @ConditionalOnProperty(name = "gresk.scheduling.enabled", havingValue = "true", matchIfMissing = true)
    static class Jobs {

        /** Evita que dos instancias del backend ejecuten a la vez un job con {@code @SchedulerLock}. */
        @Bean
        LockProvider lockProvider(DataSource dataSource) {
            return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder()
                    .withJdbcTemplate(new JdbcTemplate(dataSource))
                    .usingDbTime()
                    .build());
        }

        /** Cada vuelta de un job tiene su {@code traceId}: sus líneas de log, y las de lo que lanza en segundo plano, van juntas. */
        @Bean
        ThreadPoolTaskSchedulerCustomizer jobTraceIds() {
            return scheduler -> scheduler.setTaskDecorator(task -> () -> {
                MDC.put(TraceId.MDC_KEY, TraceId.generate());
                try {
                    task.run();
                } finally {
                    MDC.clear();
                }
            });
        }
    }
}
