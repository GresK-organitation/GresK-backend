package com.gresk.modules.artist.infrastructure.web.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistSpotifyMetricsUseCase;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.ArtistSpotifyMetricsResponse;
import com.gresk.modules.artist.infrastructure.web.mapper.metrics.ArtistSpotifyMetricsWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/artists/{artistId}/spotify-metrics")
@RequiredArgsConstructor
public class ArtistSpotifyMetricsController {

    private final GetArtistSpotifyMetricsUseCase         getMetricsUseCase;
    private final ArtistSpotifyMetricsWebMapper   mapper;

    @GetMapping
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ArtistSpotifyMetricsResponse> getMetrics(
            @PathVariable String artistId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(getMetricsUseCase.execute(artistId, promoterId)));
    }
}
