package com.gresk.shared.infrastructure.config;

import com.gresk.shared.infrastructure.web.TraceId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** El ejecutor de {@code @Async} con la configuración real de {@code application.yml}. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = AsyncConfigTest.Context.class)
@ExtendWith(OutputCaptureExtension.class)
class AsyncConfigTest {

    @Configuration
    @ImportAutoConfiguration(TaskExecutionAutoConfiguration.class)
    @Import({AsyncConfig.class, Tasks.class})
    static class Context {}

    static class Tasks {

        @Async
        public CompletableFuture<String> threadAndTrace() {
            return CompletableFuture.completedFuture(Thread.currentThread().getName() + "|" + TraceId.current());
        }

        @Async
        public void fail() {
            throw new IllegalStateException("fallo de prueba");
        }
    }

    @Autowired private Tasks                  tasks;
    @Autowired private ThreadPoolTaskExecutor executor;

    @AfterEach
    void clear() {
        MDC.clear();
    }

    @Test
    void laTareaLlevaElTraceIdDeLaPeticionYNoSeQuedaEnElHilo() throws Exception {
        MDC.put(TraceId.MDC_KEY, "abc");
        assertThat(tasks.threadAndTrace().get(5, TimeUnit.SECONDS)).startsWith("gresk-async-").endsWith("|abc");

        MDC.clear();
        for (int i = 0; i < executor.getCorePoolSize() * 2; i++) {
            assertThat(tasks.threadAndTrace().get(5, TimeUnit.SECONDS)).endsWith("|null");
        }
    }

    @Test
    void elPoolYLaColaTienenLimite() {
        assertThat(executor.getMaxPoolSize()).isEqualTo(16);
        assertThat(executor.getQueueCapacity()).isEqualTo(500);
    }

    @Test
    void unErrorNoControladoQuedaEnElLogConSuTarea(CapturedOutput output) throws Exception {
        tasks.fail();

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!output.getOut().contains("fallo de prueba") && System.nanoTime() < deadline) Thread.sleep(20);
        assertThat(output.getOut()).contains("Tasks.fail").contains("fallo de prueba");
    }
}
