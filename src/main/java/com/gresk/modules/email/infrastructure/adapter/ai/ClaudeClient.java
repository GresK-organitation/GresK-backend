package com.gresk.modules.email.infrastructure.adapter.ai;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Solo la llamada a Claude, con su límite de peticiones y su circuito. Va aparte para que las respuestas que no se entienden, que no dicen nada
 * de la salud del servicio, no abran el circuito.
 */
@Component
@RequiredArgsConstructor
class ClaudeClient {

    private static final int MAX_ANSWER_TOKENS = 2048;

    private final AnthropicChatModel model;

    @RateLimiter(name = "claudeApi")
    @CircuitBreaker(name = "claudeApi")
    public ChatResponse call(String instructions, String data) {
        return model.call(new Prompt(List.of(new SystemMessage(instructions), new UserMessage(data)),
                AnthropicChatOptions.builder().maxTokens(MAX_ANSWER_TOKENS).temperature(0.0).build()));
    }
}
