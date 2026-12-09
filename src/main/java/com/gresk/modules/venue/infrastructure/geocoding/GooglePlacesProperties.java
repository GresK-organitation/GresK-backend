package com.gresk.modules.venue.infrastructure.geocoding;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "gresk.venue.google-places")
public record GooglePlacesProperties(
        @DefaultValue("") String apiKey
) {
}
