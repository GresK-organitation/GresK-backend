package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.port.in.nearby.SearchNearbyArtistsUseCase;
import com.gresk.modules.discovery.domain.model.nearby.ProximityDiscoveryFilters;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistsResponse;
import com.gresk.modules.discovery.infrastructure.web.mapper.NearbyFilterQueryMapper;
import com.gresk.modules.discovery.infrastructure.web.mapper.NearbyWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/discovery/proximity")
@RequiredArgsConstructor
@Tag(name = "Discovery Proximity", description = "Radar de proximidad: artistas emergentes con evento en vivo cerca del usuario")
@PreAuthorize("isAuthenticated()")
public class DiscoveryProximityController {

    private final SearchNearbyArtistsUseCase searchNearbyArtistsUseCase;
    private final NearbyFilterQueryMapper filterQueryMapper;
    private final NearbyWebMapper responseMapper;

    @GetMapping("/nearby")
    @Operation(summary = "Artistas emergentes con evento en vivo dentro de un radio real, filtrables por "
            + "género y precio, cada uno vinculado a una canción reproducible")
    public ResponseEntity<NearbyArtistsResponse> nearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "3000") int radiusMeters,
            @RequestParam(required = false) Set<String> genres,
            @RequestParam(required = false) BigDecimal maxPriceEur,
            @RequestParam(required = false) String dateRange) {

        ProximityDiscoveryFilters filters = filterQueryMapper.toFilters(
                lat, lng, radiusMeters, genres, maxPriceEur, dateRange);

        var result = searchNearbyArtistsUseCase.execute(filters);
        return ResponseEntity.ok(responseMapper.toResponse(result));
    }
}
