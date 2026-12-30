package com.gresk.modules.agenda.infrastructure.adapter;

import com.fasterxml.jackson.annotation.JsonProperty;

/** La respuesta estándar de un servidor OAuth2. {@code refreshToken} y {@code expiresIn} pueden faltar. */
public record OAuthTokenResponse(@JsonProperty("access_token") String accessToken, @JsonProperty("refresh_token") String refreshToken,
                                 @JsonProperty("expires_in") Long expiresIn) {}
