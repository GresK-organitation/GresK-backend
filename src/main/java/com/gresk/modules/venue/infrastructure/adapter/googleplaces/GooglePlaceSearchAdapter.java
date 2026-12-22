package com.gresk.modules.venue.infrastructure.adapter.googleplaces;

import com.gresk.modules.venue.domain.port.out.PlaceSearchPort;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/** Sin clave, o si Google no responde, no hay sugerencias: la sala se puede dar de alta a mano. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GooglePlaceSearchAdapter implements PlaceSearchPort {

    private final GooglePlacesClient google;

    @Override
    public List<Place> search(String text) {
        if (!google.isConfigured() || text == null || text.isBlank()) return List.of();
        try {
            return google.search(text).stream().map(GooglePlaceSearchAdapter::toPlace).toList();
        } catch (FeignException | CallNotPermittedException e) {
            log.warn("Google Places no responde, el alta de salas se queda sin sugerencias: {}", e.getClass().getSimpleName());
            return List.of();
        }
    }

    private static Place toPlace(GooglePlacesDto.Place place) {
        GooglePlacesDto.Location location = place.location();
        return new Place(place.id(), place.name(), place.street(), place.component("locality"), place.component("country"),
                location == null ? null : location.latitude(), location == null ? null : location.longitude());
    }
}
