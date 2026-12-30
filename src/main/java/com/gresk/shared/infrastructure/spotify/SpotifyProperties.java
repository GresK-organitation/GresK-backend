package com.gresk.shared.infrastructure.spotify;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spotify")
public record SpotifyProperties(String clientId, String clientSecret) {}
