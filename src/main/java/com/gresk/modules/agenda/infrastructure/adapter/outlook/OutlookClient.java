package com.gresk.modules.agenda.infrastructure.adapter.outlook;

import com.gresk.modules.agenda.infrastructure.adapter.OAuthTokenResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * Entrada única a Microsoft Graph, con reintento y circuit breaker. Ver {@code docs/engineering/external-clients.md}. Canjear el código no se
 * reintenta: solo vale una vez.
 */
@Component
@CircuitBreaker(name = "outlook")
@RequiredArgsConstructor
class OutlookClient {

    static final String SCOPES = "offline_access Calendars.ReadWrite User.Read";
    private static final String RETRY = "outlook";
    /** Lo máximo que Graph deja a una suscripción de eventos es algo menos de tres días. */
    private static final Duration SUBSCRIPTION = Duration.ofMinutes(4230);

    private final OutlookApiClient api;
    private final MicrosoftOAuthApiClient oauth;
    private final OutlookProperties properties;

    OAuthTokenResponse exchange(String code) {
        return oauth.token(properties.tenantId(), Map.of("grant_type", "authorization_code", "code", code,
                "redirect_uri", properties.redirectUri(), "scope", SCOPES,
                "client_id", properties.clientId(), "client_secret", properties.clientSecret()));
    }

    @Retry(name = RETRY)
    OAuthTokenResponse refresh(String refreshToken) {
        return oauth.token(properties.tenantId(), Map.of("grant_type", "refresh_token", "refresh_token", refreshToken, "scope", SCOPES,
                "client_id", properties.clientId(), "client_secret", properties.clientSecret()));
    }

    @Retry(name = RETRY)
    OutlookDto.Account account(String bearer) {
        return api.account(bearer);
    }

    @Retry(name = RETRY)
    OutlookDto.EventPage events(String bearer, Instant from, Instant to) {
        return api.events(bearer, from.toString(), to.toString());
    }

    /** @throws IllegalArgumentException si el enlace no es de Graph: con él se mandaría el token a otro sitio */
    @Retry(name = RETRY)
    OutlookDto.EventPage events(String bearer, String link) {
        if (!link.startsWith(properties.graphUrl() + "/")) throw new IllegalArgumentException("El enlace de sincronización no es de Graph");
        return api.events(URI.create(link), bearer);
    }

    @Retry(name = RETRY)
    OutlookDto.Event insert(String bearer, OutlookDto.NewEvent event) {
        return api.insert(bearer, event);
    }

    OutlookDto.Subscription subscribe(String bearer, String secret) {
        return api.subscribe(bearer, new OutlookDto.NewSubscription("created,updated,deleted", properties.webhookUrl(), "me/events",
                Instant.now().plus(SUBSCRIPTION).toString(), secret));
    }

    @Retry(name = RETRY)
    void unsubscribe(String bearer, String id) {
        api.unsubscribe(bearer, id);
    }
}
