package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.port.in.nearby.SearchNearbyArtistsUseCase;
import com.gresk.modules.discovery.domain.model.nearby.NearbyDateRange;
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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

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
            @Parameter(description = "Latitud", example = "41.3874") @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @Parameter(description = "Longitud", example = "2.1686") @RequestParam @DecimalMin("-180") @DecimalMax("180") double lng,
            @RequestParam(defaultValue = "3000") @Min(200) @Max(10_000) int radiusMeters,
            @Parameter(description = "Géneros del concierto", example = "INDIE") @RequestParam(required = false) Set<@NotNull MusicGenre> genres,
            @RequestParam(required = false) @PositiveOrZero BigDecimal maxPriceEur,
            @RequestParam(defaultValue = "THIS_WEEK") NearbyDateRange dateRange) {
        Instant now = Instant.now();
        NearbyFilters filters = new NearbyFilters(Coordinates.of(lat, lng), new SearchRadius(radiusMeters),
                genres == null ? Set.of() : genres, maxPriceEur, now,
                dateRange.until(now));
        return mapper.toResponse(searchNearby.execute(filters));
    }
}
