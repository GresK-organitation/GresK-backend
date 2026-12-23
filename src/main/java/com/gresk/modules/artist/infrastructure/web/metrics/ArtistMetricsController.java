package com.gresk.modules.artist.infrastructure.web.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistSpotifyMetricsUseCase;
import com.gresk.modules.artist.application.port.in.metrics.GetArtistTourHistoryUseCase;
import com.gresk.modules.artist.application.port.in.metrics.GetArtistTractionUseCase;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.ArtistSpotifyMetricsResponse;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.ArtistTractionResponse;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.TourPerformanceResponse;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Métricas de artistas", description = "Spotify, Bandsintown e historial de conciertos de un artista")
@RestController
@RequestMapping("/api/v1/artists/{artistId}")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class ArtistMetricsController {

    private static final String NOT_MEASURED = "El artista no existe, no es mío o todavía no se ha medido";

    private final GetArtistSpotifyMetricsUseCase getSpotifyMetrics;
    private final GetArtistTractionUseCase getTraction;
    private final GetArtistTourHistoryUseCase getTourHistory;
    private final SecurityContextService security;

    @GetMapping("/spotify-metrics")
    @Operation(summary = "Ver sus métricas de Spotify", description = "La última medición; se mide cada tres días.")
    @ApiResponse(responseCode = "200", description = "La última medición")
    @ApiResponse(responseCode = "404", description = NOT_MEASURED)
    public ArtistSpotifyMetricsResponse spotifyMetrics(@PathVariable UUID artistId) {
        return ArtistSpotifyMetricsResponse.of(getSpotifyMetrics.execute(artistId, security.currentUserId()));
    }

    @GetMapping("/traction")
    @Operation(summary = "Ver su tracción en Bandsintown", description = "La última medición; se mide cada tres días.")
    @ApiResponse(responseCode = "200", description = "La última medición")
    @ApiResponse(responseCode = "404", description = NOT_MEASURED)
    public ArtistTractionResponse traction(@PathVariable UUID artistId) {
        return ArtistTractionResponse.of(getTraction.execute(artistId, security.currentUserId()));
    }

    @GetMapping("/tour-history")
    @Operation(summary = "Ver cómo fueron sus conciertos conmigo", description = "Los terminados, los más recientes primero.")
    @ApiResponse(responseCode = "200", description = "Hasta 500 conciertos, vacío si no hay")
    @ApiResponse(responseCode = "404", description = "El artista no existe o no es mío")
    public List<TourPerformanceResponse> tourHistory(@PathVariable UUID artistId) {
        return getTourHistory.execute(artistId, security.currentUserId()).stream().map(TourPerformanceResponse::of).toList();
    }
}
