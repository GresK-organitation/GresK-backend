package com.gresk.modules.venue.infrastructure.adapter.googleplaces;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Entrada única a Google Places, con reintento y circuit breaker. Ver {@code docs/engineering/external-clients.md}. */
@Component
@CircuitBreaker(name = "googlePlaces")
@Retry(name = "googlePlaces")
public class GooglePlacesClient {

    /** Google cobra según los campos que se piden. */
    private static final String FIELDS =
            "places.id,places.displayName,places.formattedAddress,places.location,places.addressComponents";

    private final GooglePlacesApiClient api;
    private final String apiKey;

    public GooglePlacesClient(GooglePlacesApiClient api, @Value("${gresk.venue.google-places.api-key}") String apiKey) {
        this.api = api;
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    public GooglePlacesDto.SearchResponse search(String text) {
        return api.searchText(apiKey, FIELDS, new GooglePlacesDto.SearchRequest(text));
    }
}
