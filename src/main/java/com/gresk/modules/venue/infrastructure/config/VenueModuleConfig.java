package com.gresk.modules.venue.infrastructure.config;

import com.gresk.modules.venue.infrastructure.geocoding.GooglePlacesProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GooglePlacesProperties.class)
public class VenueModuleConfig {
}
