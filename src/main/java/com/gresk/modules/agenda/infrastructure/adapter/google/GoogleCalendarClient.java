package com.gresk.modules.agenda.infrastructure.adapter.google;

import com.gresk.modules.agenda.infrastructure.adapter.OAuthTokenResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Entrada única a Google Calendar, con reintento y circuit breaker. Ver {@code docs/engineering/external-clients.md}. Canjear el código no se
 * reintenta: solo vale una vez.
 */
@Component
@CircuitBreaker(name = "googleCalendar")
@RequiredArgsConstructor
class GoogleCalendarClient {

    private static final String RETRY = "googleCalendar";

    private final GoogleCalendarApiClient api;
    private final GoogleOAuthApiClient oauth;
    private final GoogleCalendarProperties properties;

    OAuthTokenResponse exchange(String code) {
        return oauth.token(Map.of("grant_type", "authorization_code", "code", code, "redirect_uri", properties.redirectUri(),
                "client_id", properties.clientId(), "client_secret", properties.clientSecret()));
    }

    @Retry(name = RETRY)
    OAuthTokenResponse refresh(String refreshToken) {
        return oauth.token(Map.of("grant_type", "refresh_token", "refresh_token", refreshToken,
                "client_id", properties.clientId(), "client_secret", properties.clientSecret()));
    }

    @Retry(name = RETRY)
    void revoke(String refreshToken) {
        oauth.revoke(Map.of("token", refreshToken));
    }

    @Retry(name = RETRY)
    String email(String bearer) {
        return api.account(bearer).email();
    }

    /** Desde {@code syncToken} o, sin él, lo que empieza de {@code from} en adelante. */
    @Retry(name = RETRY)
    GoogleCalendarDto.EventPage events(String bearer, String syncToken, Instant from, String pageToken) {
        return api.events(bearer, syncToken, syncToken == null ? from.toString() : null, pageToken);
    }

    @Retry(name = RETRY)
    GoogleCalendarDto.Event insert(String bearer, GoogleCalendarDto.Event event) {
        return api.insert(bearer, event);
    }

    GoogleCalendarDto.Watch watch(String bearer, String secret) {
        return api.watch(bearer, new GoogleCalendarDto.WatchRequest(UUID.randomUUID().toString(), "web_hook", properties.webhookUrl(), secret));
    }

    @Retry(name = RETRY)
    void stop(String bearer, GoogleCalendarDto.StopRequest request) {
        api.stop(bearer, request);
    }
}
