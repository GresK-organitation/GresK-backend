package com.gresk.shared.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Map;

/**
 * Trabajo en segundo plano ({@code @Async}). El pool es el de Spring Boot, con nombre y límites en
 * {@code spring.task.execution}. Con la cola llena, la tarea se rechaza con una excepción a quien la
 * lanza. No se ejecuta en el hilo de la petición ({@code CallerRunsPolicy}) a propósito: un listener
 * {@code AFTER_COMMIT} correría dentro de la transacción ya confirmada y perdería lo que escribiera.
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /** Copia el MDC de quien lanza la tarea: sus líneas de log llevan el {@code traceId} de la petición. */
    @Bean
    TaskDecorator mdcTaskDecorator() {
        return task -> {
            Map<String, String> context = MDC.getCopyOfContextMap();
            return () -> {
                if (context != null) MDC.setContextMap(context);
                try {
                    task.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }

    /** Un {@code @Async void} no tiene a quién devolver el error: sin esto se perdería el contexto. */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (error, method, params) -> log.error("Error no controlado en la tarea en segundo plano {}.{}",
                method.getDeclaringClass().getSimpleName(), method.getName(), error);
    }
}
