package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.port.in.nearby.SearchNearbyArtistsUseCase;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;
import com.gresk.modules.discovery.domain.model.nearby.SearchRadius;
import com.gresk.modules.discovery.infrastructure.web.dto.NearbyArtistsResponse;
import com.gresk.modules.discovery.infrastructure.web.mapper.NearbyWebMapper;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.Coordinates;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/discovery/proximity/nearby")
@Tag(name = "Radar", description = "Artistas que tocan cerca")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class NearbyArtistsController {

    private final SearchNearbyArtistsUseCase searchNearby;
    private final NearbyWebMapper mapper;

    @GetMapping
    @Operation(summary = "Artistas que tocan cerca de un punto",
            description = "De más cerca a más lejos, cada uno con un fragmento de una canción si está en Spotify. Si no hay nada en ese "
                    + "radio, se amplía hasta 15 km y `filtersWereWidened` lo indica.")
    @ApiResponse(responseCode = "200", description = "Los artistas; vacío si no toca nadie cerca")
    @ApiResponse(responseCode = "400", description = "El punto, el radio o algún filtro no son válidos")
    public NearbyArtistsResponse nearby(
            @Parameter(description = "Latitud", example = "41.3874") @RequestParam double lat,
            @Parameter(description = "Longitud", example = "2.1686") @RequestParam double lng,
            @Parameter(description = "De 200 a 10000") @RequestParam(defaultValue = "3000") int radiusMeters,
            @Parameter(description = "Géneros del concierto", example = "INDIE") @RequestParam(required = false) Set<String> genres,
            @RequestParam(required = false) BigDecimal maxPriceEur,
            @RequestParam(required = false) String dateRange) {
        Instant now = Instant.now();
        NearbyFilters filters = new NearbyFilters(Coordinates.of(lat, lng), SearchRadius.ofMeters(radiusMeters),
                genres == null ? Set.of() : genres.stream().map(MusicGenre::valueOf).collect(Collectors.toSet()), maxPriceEur, now,
                until(now, dateRange));
        return mapper.toResponse(searchNearby.execute(filters));
    }

    private static Instant until(Instant now, String dateRange) {
        if ("TODAY".equalsIgnoreCase(dateRange)) return now.plus(1, ChronoUnit.DAYS);
        if ("THIS_WEEKEND".equalsIgnoreCase(dateRange)) return now.plus(4, ChronoUnit.DAYS);
        return now.plus(7, ChronoUnit.DAYS);
    }
}
