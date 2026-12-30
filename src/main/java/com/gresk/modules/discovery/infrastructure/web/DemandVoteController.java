package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandHeatmapUseCase;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandSummaryUseCase;
import com.gresk.modules.discovery.application.port.in.demand.GetMyDemandUseCase;
import com.gresk.modules.discovery.application.port.in.demand.RaiseDemandSignalUseCase;
import com.gresk.modules.discovery.application.port.in.demand.WithdrawDemandSignalUseCase;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;
import com.gresk.modules.discovery.domain.model.demand.DemandSource;
import com.gresk.modules.discovery.infrastructure.web.dto.DemandHeatmapResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.DemandSummaryResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.MyDemandResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.RaiseDemandRequest;
import com.gresk.modules.discovery.infrastructure.web.dto.RaiseDemandResponse;
import com.gresk.modules.discovery.infrastructure.web.mapper.DemandWebMapper;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/discovery/bring-them/artists/{artistId}")
@Tag(name = "Bring Them", description = "Votos para que un artista venga a tu ciudad")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class DemandVoteController {

    private final RaiseDemandSignalUseCase raiseSignal;
    private final WithdrawDemandSignalUseCase withdrawSignal;
    private final GetArtistDemandHeatmapUseCase getHeatmap;
    private final GetArtistDemandSummaryUseCase getSummary;
    private final GetMyDemandUseCase getMyDemand;
    private final DemandWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/votes")
    @Operation(summary = "Pedir que un artista venga a mi ciudad", description = "Vale para la ciudad del perfil. Repetirlo no hace nada.")
    @ApiResponse(responseCode = "200", description = "Cómo quedan los votos")
    @ApiResponse(responseCode = "404", description = "No existe el artista")
    @ApiResponse(responseCode = "409", description = "El artista ya es demasiado conocido")
    @ApiResponse(responseCode = "422", description = "No tengo ciudad en el perfil")
    @ApiResponse(responseCode = "429", description = "Ha llegado al máximo de votos del día")
    public RaiseDemandResponse raise(@PathVariable UUID artistId, @Valid @RequestBody(required = false) RaiseDemandRequest request) {
        DemandSource source = request == null || request.source() == null ? DemandSource.ARTIST_PROFILE : request.source();
        return mapper.toResponse(raiseSignal.execute(new RaiseDemandSignalCommand(ArtistId.of(artistId), currentUser(), source)));
    }

    @DeleteMapping("/votes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar mi voto")
    @ApiResponse(responseCode = "204", description = "Retirado, o no lo había")
    public void withdraw(@PathVariable UUID artistId) {
        withdrawSignal.execute(new WithdrawDemandSignalCommand(ArtistId.of(artistId), currentUser()));
    }

    @GetMapping("/heatmap")
    @Operation(summary = "El mapa de demanda de un artista", description = "De la ciudad con más votos a la que menos.")
    @ApiResponse(responseCode = "200", description = "Una celda por ciudad; vacío si nadie lo pide")
    @ApiResponse(responseCode = "400", description = "Algún parámetro no es válido")
    public DemandHeatmapResponse heatmap(
            @PathVariable UUID artistId,
            @Parameter(description = "Días que cuentan como recientes; sin valor, 28") @RequestParam(required = false) @Min(1) @Max(365) Integer windowDays,
            @Parameter(description = "Votos mínimos para que salga una ciudad") @RequestParam(defaultValue = "1") @Min(1) int minVotesPerCell,
            @RequestParam(defaultValue = "50") int limit) {
        return mapper.toResponse(getHeatmap.execute(
                new GetArtistDemandHeatmapQuery(ArtistId.of(artistId), windowDays, minVotesPerCell, limit)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Cuánta gente pide a un artista")
    @ApiResponse(responseCode = "200", description = "Los votos activos en total")
    public DemandSummaryResponse summary(@PathVariable UUID artistId) {
        return mapper.toResponse(getSummary.execute(ArtistId.of(artistId)));
    }

    @GetMapping("/me")
    @Operation(summary = "Mi voto y el puesto de mi ciudad")
    @ApiResponse(responseCode = "200", description = "Los datos de la ciudad van vacíos si no la he puesto en el perfil")
    public MyDemandResponse me(@PathVariable UUID artistId) {
        return mapper.toResponse(getMyDemand.execute(ArtistId.of(artistId), currentUser()));
    }

    private UserId currentUser() {
        return UserId.of(security.currentUserId());
    }
}
