package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.domain.exception.InvalidOAuthStateException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Las conexiones empezadas y todavía sin terminar. Cada {@code state} vale una vez y diez minutos.
 *
 * <p>Están en memoria: si se reinicia a media conexión, o si hubiera varias instancias, hay que volver a empezar.
 */
@Component
class CalendarOAuthStates {

    private static final Duration TTL = Duration.ofMinutes(10);
    private static final int BYTES = 24;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Pending> pending = new ConcurrentHashMap<>();

    String issue(PromoterId promoterId, CalendarProvider provider) {
        Instant now = Instant.now();
        pending.values().removeIf(other -> other.expiresAt().isBefore(now));
        byte[] bytes = new byte[BYTES];
        random.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        pending.put(state, new Pending(promoterId, provider, now.plus(TTL)));
        return state;
    }

    /** De quién es la conexión. */
    PromoterId consume(String state, CalendarProvider provider) {
        Pending found = state == null ? null : pending.remove(state);
        if (found == null || found.expiresAt().isBefore(Instant.now()) || found.provider() != provider) throw new InvalidOAuthStateException();
        return found.promoterId();
    }

    private record Pending(PromoterId promoterId, CalendarProvider provider, Instant expiresAt) {}
}
