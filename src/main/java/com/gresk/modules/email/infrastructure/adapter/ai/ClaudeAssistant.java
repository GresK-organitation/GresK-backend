package com.gresk.modules.email.infrastructure.adapter.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.email.domain.exception.AiBadResponseException;
import com.gresk.modules.email.domain.exception.AiUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.function.Function;

/** Pregunta a Claude algo que se contesta con un JSON y traduce los fallos. Lo que se le manda y lo que contesta no se registra nunca. */
@Slf4j
@Component
@RequiredArgsConstructor
class ClaudeAssistant {

    static final String ERRORS = "gresk.ai.errors";

    private final ClaudeClient claude;
    private final AiJson json;
    private final MeterRegistry metrics;

    <T> AiAnswer<T> ask(String instructions, String data, Function<JsonNode, T> read) {
        ChatResponse response = call(instructions, data);
        long tokens = tokens(response);
        String text = response.getResult() == null ? null : response.getResult().getOutput().getText();
        return new AiAnswer<>(json.parse(text).map(read).orElseThrow(() -> {
            count("respuesta_no_valida");
            return new AiBadResponseException(tokens);
        }), tokens);
    }

    private ChatResponse call(String instructions, String data) {
        try {
            return claude.call(instructions, data);
        } catch (CallNotPermittedException e) {
            count("circuito_abierto");
            throw new AiUnavailableException("lleva un rato fallando y no se le llama");
        } catch (RequestNotPermitted e) {
            count("limite_de_peticiones");
            throw new AiUnavailableException("demasiadas peticiones a la vez");
        } catch (TransientAiException | NonTransientAiException | RestClientException e) {
            count("sin_respuesta");
            log.warn("Claude ha fallado: {} {}", e.getClass().getSimpleName(), status(e));
            throw new AiUnavailableException("no contesta");
        }
    }

    private void count(String reason) {
        metrics.counter(ERRORS, "motivo", reason).increment();
    }

    private static long tokens(ChatResponse response) {
        Usage usage = response.getMetadata() == null ? null : response.getMetadata().getUsage();
        return usage == null || usage.getTotalTokens() == null ? 0 : usage.getTotalTokens();
    }

    /** El código HTTP con el que empieza el mensaje de Spring AI. El resto puede citar lo que se envió. */
    private static String status(RuntimeException e) {
        String message = e.getMessage() == null ? "" : e.getMessage();
        int end = message.indexOf(" - ");
        return end > 0 && end <= 8 ? message.substring(0, end) : "";
    }
}
