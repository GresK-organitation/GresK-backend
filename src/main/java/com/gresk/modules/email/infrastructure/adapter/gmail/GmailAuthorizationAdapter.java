package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeRequestUrl;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.GenericUrl;
import com.google.api.services.gmail.GmailScopes;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.GmailAuthorizationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GmailAuthorizationAdapter implements GmailAuthorizationPort {

    /** Leer el buzón y enviar desde él. Nada más: ni borrar ni cambiar ajustes. */
    private static final List<String> SCOPES = List.of(GmailScopes.GMAIL_READONLY, GmailScopes.GMAIL_SEND);

    private final GmailProperties properties;
    private final GmailClients clients;
    private final GmailCalls google;

    @Override
    public String authorizationUrl(String state) {
        // Google solo da la credencial que dura si se le pide el consentimiento cada vez
        return new GoogleAuthorizationCodeRequestUrl(properties.clientId(), properties.redirectUri(), SCOPES)
                .setState(state).setAccessType("offline").set("prompt", "consent").build();
    }

    @Override
    public GmailTokens exchange(String code) {
        GoogleTokenResponse response = google.once(() -> (GoogleTokenResponse) new GoogleAuthorizationCodeTokenRequest(clients.transport(),
                GmailClients.JSON, properties.tokenUrl(), properties.clientId(), properties.clientSecret(), code, properties.redirectUri())
                .setRequestInitializer(clients::withTimeouts).execute());
        if (response.getRefreshToken() == null) throw GmailNotConnectedException.authorizationLost();
        return new GmailTokens(response.getAccessToken(), response.getRefreshToken(), expiresAt(response));
    }

    @Override
    public GmailTokens refresh(GmailTokens tokens) {
        TokenResponse response = google.repeatable(() -> new GoogleRefreshTokenRequest(clients.transport(), GmailClients.JSON, tokens.refreshToken(),
                properties.clientId(), properties.clientSecret())
                .setTokenServerUrl(new GenericUrl(properties.tokenUrl())).setRequestInitializer(clients::withTimeouts).execute());
        String refreshToken = response.getRefreshToken() == null ? tokens.refreshToken() : response.getRefreshToken();
        return new GmailTokens(response.getAccessToken(), refreshToken, expiresAt(response));
    }

    private static Instant expiresAt(TokenResponse response) {
        return response.getExpiresInSeconds() == null ? null : Instant.now().plusSeconds(response.getExpiresInSeconds());
    }
}
