package com.gresk.shared.infrastructure.spotify;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

/**
 * Token de máquina de Spotify (flujo Client Credentials). Dura una hora: se guarda y se renueva un
 * minuto antes de caducar, en vez de pedir uno por llamada.
 */
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(SpotifyProperties.class)
public class SpotifyTokenService {

    private static final int      DEFAULT_LIFETIME_SECONDS = 3600;
    private static final Duration RENEWAL_MARGIN           = Duration.ofMinutes(1);

    private final SpotifyAuthClient authClient;
    private final SpotifyProperties properties;

    private Token current;

    private record Token(String header, Instant renewAt) {}

    /** Devuelve la cabecera {@code Bearer {token}} lista para usar. */
    public synchronized String getBearerToken() {
        if (current == null || !Instant.now().isBefore(current.renewAt())) {
            current = requestToken();
        }
        return current.header();
    }

    /** Olvida un token rechazado, salvo que otra petición ya lo haya renovado. */
    synchronized void discard(String header) {
        if (current != null && current.header().equals(header)) current = null;
    }

    private Token requestToken() {
        String credentials = properties.clientId() + ":" + properties.clientSecret();
        String basicAuth = "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        SpotifyDto.SpotifyTokenResponse response =
                authClient.getToken(basicAuth, Map.of("grant_type", "client_credentials"));

        int lifetime = response.expiresIn() != null ? response.expiresIn() : DEFAULT_LIFETIME_SECONDS;
        return new Token("Bearer " + response.accessToken(), Instant.now().plusSeconds(lifetime).minus(RENEWAL_MARGIN));
    }
}
