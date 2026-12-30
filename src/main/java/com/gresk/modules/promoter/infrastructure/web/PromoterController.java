package com.gresk.modules.promoter.infrastructure.web;

import com.gresk.modules.promoter.application.port.in.GetBringThemBoardUseCase;
import com.gresk.modules.promoter.application.port.in.GetDemandMilestonesUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterDashboardUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterEventsUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterProfileUseCase;
import com.gresk.modules.promoter.application.port.in.GetRecentArtistsUseCase;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterLogoUseCase;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterProfileUseCase;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.infrastructure.web.dto.CityDemandLeadResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.CityDemandMilestoneResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.PromoterDashboardResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.PromoterEventResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.PromoterResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.RecentArtistResponse;
import com.gresk.modules.promoter.infrastructure.web.dto.UpdatePromoterProfileRequest;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/promoters/me")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Perfil de promotora", description = "El perfil propio, sus cifras y la demanda en su ciudad. Solo promotoras")
@RequiredArgsConstructor
public class PromoterController {

    private final GetPromoterProfileUseCase getProfile;
    private final GetPromoterDashboardUseCase getDashboard;
    private final GetPromoterEventsUseCase getEvents;
    private final GetRecentArtistsUseCase getRecentArtists;
    private final GetBringThemBoardUseCase getBringThemBoard;
    private final GetDemandMilestonesUseCase getDemandMilestones;
    private final UpdatePromoterProfileUseCase updateProfile;
    private final UpdatePromoterLogoUseCase updateLogo;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Mi perfil")
    @ApiResponse(responseCode = "200", description = "El perfil")
    @ApiResponse(responseCode = "403", description = "La cuenta no está activa")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora")
    public PromoterResponse profile() {
        return PromoterResponse.from(getProfile.execute(security.currentUserId()));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Mi panel", description = "Perfil, cifras de venta de todos mis conciertos y demanda de los fans en mi ciudad.")
    @ApiResponse(responseCode = "200", description = "El panel")
    @ApiResponse(responseCode = "403", description = "La cuenta no está activa")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora")
    public PromoterDashboardResponse dashboard() {
        return PromoterDashboardResponse.from(getDashboard.execute(security.currentUserId()));
    }

    @GetMapping("/events")
    @Operation(summary = "Mis conciertos con sus ventas",
            description = "Todos, sin paginar: el panel suma sobre la lista completa. Los más lejanos en el futuro primero.")
    @ApiResponse(responseCode = "200", description = "Los conciertos")
    public List<PromoterEventResponse> events() {
        return getEvents.execute(security.currentUserId()).stream().map(PromoterEventResponse::from).toList();
    }

    @GetMapping("/artists/recent")
    @Operation(summary = "Artistas que he programado", description = "Los diez últimos.")
    @ApiResponse(responseCode = "200", description = "Los artistas")
    public List<RecentArtistResponse> recentArtists() {
        return getRecentArtists.execute(security.currentUserId()).stream().map(RecentArtistResponse::from).toList();
    }

    @GetMapping("/bring-them/demand")
    @Operation(summary = "Artistas que piden los fans de una ciudad", description = "Los más votados primero.")
    @ApiResponse(responseCode = "200", description = "Los artistas y sus votos")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora y no se ha indicado ciudad")
    public List<CityDemandLeadResponse> bringThemDemand(
            @Parameter(description = "Nombre o slug de la ciudad; si falta, la mía") @RequestParam(required = false) String citySlug,
            @Parameter(description = "Votos mínimos") @RequestParam(defaultValue = "1") int minVotes,
            @Parameter(description = "Máximo de artistas, hasta 100") @RequestParam(defaultValue = "20") int limit) {
        var query = new BringThemBoardQuery(security.currentUserId(), citySlug, minVotes, limit);
        return getBringThemBoard.execute(query).stream().map(CityDemandLeadResponse::from).toList();
    }

    @GetMapping("/bring-them/milestones")
    @Operation(summary = "Hitos de votos del último mes",
            description = "Artistas que han llegado a 25, 50, 100 o 250 votos en mi ciudad, y los míos en cualquiera. El más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Uno por artista y ciudad, el mayor")
    @ApiResponse(responseCode = "403", description = "La cuenta no está activa")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora")
    public List<CityDemandMilestoneResponse> demandMilestones() {
        return getDemandMilestones.execute(security.currentUserId()).stream().map(CityDemandMilestoneResponse::from).toList();
    }

    @PutMapping
    @Operation(summary = "Editar mi perfil", description = "Sustituye el nombre, la dirección y la descripción, y los géneros si se mandan.")
    @ApiResponse(responseCode = "204", description = "Perfil guardado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "La cuenta no está activa")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora")
    public ResponseEntity<Void> updateProfile(@Valid @RequestBody UpdatePromoterProfileRequest request) {
        updateProfile.execute(security.currentUserId(), request.toCommand());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cambiar mi logo", description = "JPEG, PNG o WebP.")
    @ApiResponse(responseCode = "204", description = "Logo guardado")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de promotora")
    @ApiResponse(responseCode = "413", description = "La imagen pesa demasiado")
    @ApiResponse(responseCode = "502", description = "No se ha podido guardar la imagen")
    public ResponseEntity<Void> updateLogo(@RequestPart("file") MultipartFile file) {
        updateLogo.execute(security.currentUserId(), FileUploads.profileImage(file));
        return ResponseEntity.noContent().build();
    }
}
