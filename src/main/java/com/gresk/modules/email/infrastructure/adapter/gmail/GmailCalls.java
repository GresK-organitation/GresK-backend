package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpResponseException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Hace las llamadas a Google: las repite si fallan por algo pasajero, deja de llamar si no para de fallar y traduce los errores. Lo que responde
 * Google se queda aquí: ni las excepciones ni el registro llevan más que el código.
 */
@Slf4j
@Component
class GmailCalls {

    private static final String INSTANCE = "gmail";
    private static final Set<String> QUOTA_REASONS = Set.of("rateLimitExceeded", "userRateLimitExceeded", "quotaExceeded", "dailyLimitExceeded");

    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    GmailCalls(CircuitBreakerRegistry circuitBreakers, RetryRegistry retries) {
        this.circuitBreaker = circuitBreakers.circuitBreaker(INSTANCE);
        this.retry = retries.retry(INSTANCE);
    }

    /** Una lectura, o algo que se puede repetir sin consecuencias. */
    <T> T repeatable(GoogleCall<T> call) {
        return repeatable(call, () -> {
            throw new GmailUnavailableException("no encuentra lo que se le pide");
        });
    }

    /** @param notFound qué hacer si Google responde 404 */
    <T> T repeatable(GoogleCall<T> call, Supplier<T> notFound) {
        return retry.executeSupplier(() -> once(call, notFound));
    }

    /** Algo que no se puede repetir: enviar un correo o canjear un código. */
    <T> T once(GoogleCall<T> call) {
        return once(call, () -> {
            throw new GmailUnavailableException("no encuentra lo que se le pide");
        });
    }

    private <T> T once(GoogleCall<T> call, Supplier<T> notFound) {
        try {
            return circuitBreaker.executeSupplier(() -> translate(call, notFound));
        } catch (CallNotPermittedException e) {
            throw new GmailUnavailableException("lleva un rato fallando y no se le llama");
        }
    }

    private static <T> T translate(GoogleCall<T> call, Supplier<T> notFound) {
        try {
            return call.run();
        } catch (HttpResponseException e) {
            if (e.getStatusCode() == 404) return notFound.get();
            log.warn("Google ha respondido {} {}", e.getStatusCode(), reason(e));
            if (isAuthorizationLost(e)) throw GmailNotConnectedException.authorizationLost();
            throw new GmailUnavailableException("ha respondido " + e.getStatusCode());
        } catch (IOException e) {
            log.warn("No se ha podido hablar con Google: {}", e.getClass().getSimpleName());
            throw new GmailUnavailableException("no contesta");
        }
    }

    /** Un 403 también es la forma de decir que se le llama demasiado: eso no es haber perdido el permiso. */
    private static boolean isAuthorizationLost(HttpResponseException e) {
        if (e instanceof TokenResponseException) return "invalid_grant".equals(reason(e));
        return e.getStatusCode() == 401 || (e.getStatusCode() == 403 && !QUOTA_REASONS.contains(reason(e)));
    }

    private static String reason(HttpResponseException e) {
        if (e instanceof TokenResponseException token) return token.getDetails() == null ? "" : token.getDetails().getError();
        if (e instanceof GoogleJsonResponseException json && json.getDetails() != null && json.getDetails().getErrors() != null
                && !json.getDetails().getErrors().isEmpty()) {
            return String.valueOf(json.getDetails().getErrors().getFirst().getReason());
        }
        return "";
    }

    @FunctionalInterface
    interface GoogleCall<T> {
        T run() throws IOException;
    }
}
