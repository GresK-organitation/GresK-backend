package com.gresk.modules.venue.infrastructure.geocoding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.venue.domain.port.out.VenueGeocodingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Adaptador a la Places API (New) de Google: {@code searchText} para autocompletar/buscar por
 * texto libre, {@code places/{id}} para resolver un {@code externalPlaceId} concreto. Si no hay
 * API key configurada (`gresk.venue.google-places.api-key`), degrada a "sin sugerencias" en vez
 * de fallar — no debe bloquear el alta manual de un recinto en entornos sin credenciales (dev/test).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GooglePlacesGeocodingAdapter implements VenueGeocodingPort {

    private static final String SEARCH_TEXT_URL   = "https://places.googleapis.com/v1/places:searchText";
    private static final String PLACE_DETAILS_URL = "https://places.googleapis.com/v1/places/";
    private static final String FIELD_MASK =
            "places.id,places.displayName,places.formattedAddress,places.location,places.addressComponents,"
          + "id,displayName,formattedAddress,location,addressComponents";

    private final GooglePlacesProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public List<GeocodingCandidate> autocomplete(String query) {
        if (properties.apiKey().isBlank() || query == null || query.isBlank()) {
            return List.of();
        }
        try {
            String body = objectMapper.writeValueAsString(Map.of("textQuery", query));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SEARCH_TEXT_URL))
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", properties.apiKey())
                    .header("X-Goog-FieldMask", FIELD_MASK)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            List<GeocodingCandidate> candidates = new ArrayList<>();
            objectMapper.readTree(response.body()).path("places").forEach(place -> candidates.add(toCandidate(place)));
            return candidates;
        } catch (Exception e) {
            log.warn("Google Places autocomplete failed for query '{}': {}", query, e.getMessage());
            return List.of();
        }
    }

    @Override
    public Optional<GeocodingCandidate> resolve(String externalPlaceId) {
        if (properties.apiKey().isBlank() || externalPlaceId == null || externalPlaceId.isBlank()) {
            return Optional.empty();
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(PLACE_DETAILS_URL + externalPlaceId))
                    .header("X-Goog-Api-Key", properties.apiKey())
                    .header("X-Goog-FieldMask", FIELD_MASK)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return Optional.of(toCandidate(objectMapper.readTree(response.body())));
        } catch (Exception e) {
            log.warn("Google Places details lookup failed for place '{}': {}", externalPlaceId, e.getMessage());
            return Optional.empty();
        }
    }

    private GeocodingCandidate toCandidate(JsonNode place) {
        String placeId = place.path("id").asText(null);
        String name = place.path("displayName").path("text").asText(null);
        String route = addressComponent(place, "route");
        String streetNumber = addressComponent(place, "street_number");
        String street = route != null
                ? (streetNumber != null ? route + " " + streetNumber : route)
                : place.path("formattedAddress").asText(null);
        String city = addressComponent(place, "locality");
        String country = addressComponent(place, "country");
        JsonNode location = place.path("location");
        Double latitude = location.hasNonNull("latitude") ? location.get("latitude").asDouble() : null;
        Double longitude = location.hasNonNull("longitude") ? location.get("longitude").asDouble() : null;
        return new GeocodingCandidate(placeId, name, street, city, country, latitude, longitude);
    }

    private String addressComponent(JsonNode place, String type) {
        for (JsonNode component : place.path("addressComponents")) {
            for (JsonNode componentType : component.path("types")) {
                if (type.equals(componentType.asText())) {
                    return component.path("longText").asText(null);
                }
            }
        }
        return null;
    }
}
