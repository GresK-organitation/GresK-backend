package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;
import com.gresk.modules.discovery.application.usecase.GetArtistDemandHeatmapUseCase;
import com.gresk.modules.discovery.application.usecase.GetArtistDemandSummaryUseCase;
import com.gresk.modules.discovery.application.usecase.RaiseDemandSignalService;
import com.gresk.modules.discovery.application.usecase.WithdrawDemandSignalService;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.shared.domain.id.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/discovery/bring-them")
@RequiredArgsConstructor
@Tag(name = "Fan Demand Vote", description = "Votos de demanda geográfica por artista de usuarios finales (\"quiero que vengan a mi ciudad\")")
public class FanDemandVoteController {

    private final RaiseDemandSignalService raiseDemandSignalService;
    private final WithdrawDemandSignalService withdrawDemandSignalService;
    private final GetArtistDemandHeatmapUseCase getArtistDemandHeatmapUseCase;
    private final GetArtistDemandSummaryUseCase getArtistDemandSummaryUseCase;
    private final FanDemandVoteResponseMapper responseMapper;
    private final SecurityContextService securityContextService;

    @PostMapping("/artists/{artistId}/votes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Levanta (o reactiva) mi voto de demanda para este artista en mi ciudad")
    public ResponseEntity<RaiseDemandResponse> raise(@PathVariable String artistId,
                                                       @RequestBody(required = false) RaiseDemandRequest request) {
        UserId userId = UserId.of(securityContextService.currentUserId());
        DemandSource source = (request != null && request.source() != null) ? request.source() : DemandSource.ARTIST_PROFILE;
        var result = raiseDemandSignalService.handle(new RaiseDemandSignalCommand(ArtistId.of(artistId), userId, source));
        return ResponseEntity.ok(responseMapper.toResponse(result));
    }

    @DeleteMapping("/artists/{artistId}/votes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Retira mi voto de demanda para este artista")
    public ResponseEntity<Void> withdraw(@PathVariable String artistId) {
        UserId userId = UserId.of(securityContextService.currentUserId());
        withdrawDemandSignalService.handle(new WithdrawDemandSignalCommand(ArtistId.of(artistId), userId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/artists/{artistId}/heatmap")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Heatmap geográfico de demanda de un artista")
    public ResponseEntity<DemandHeatmapResponse> heatmap(
            @PathVariable String artistId,
            @RequestParam(required = false) Integer windowDays,
            @RequestParam(required = false) Integer minVotesPerCell,
            @RequestParam(required = false) Integer limit) {
        var heatmap = getArtistDemandHeatmapUseCase.execute(
                new GetArtistDemandHeatmapQuery(ArtistId.of(artistId), windowDays, minVotesPerCell, limit));
        return ResponseEntity.ok(responseMapper.toResponse(heatmap));
    }

    @GetMapping("/artists/{artistId}/summary")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Resumen público de demanda de un artista")
    public ResponseEntity<DemandSummaryResponse> summary(@PathVariable String artistId) {
        var summary = getArtistDemandSummaryUseCase.execute(ArtistId.of(artistId));
        return ResponseEntity.ok(responseMapper.toResponse(summary));
    }

    @GetMapping("/artists/{artistId}/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mi voto de demanda para este artista y el ranking de mi ciudad")
    public ResponseEntity<MyDemandResponse> me(@PathVariable String artistId) {
        UserId userId = UserId.of(securityContextService.currentUserId());
        var summary = getArtistDemandSummaryUseCase.execute(ArtistId.of(artistId), userId);
        return ResponseEntity.ok(responseMapper.toMyDemandResponse(summary));
    }
}
