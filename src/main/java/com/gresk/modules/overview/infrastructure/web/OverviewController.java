package com.gresk.modules.overview.infrastructure.web;

import com.gresk.modules.overview.application.port.in.GetArtistTourHistoryUseCase;
import com.gresk.modules.overview.application.port.in.GetShowOverviewUseCase;
import com.gresk.modules.overview.application.port.in.GetUnassignedQueueUseCase;
import com.gresk.modules.overview.application.port.in.SearchPromoterDataUseCase;
import com.gresk.modules.overview.application.port.in.SuggestShowsForEmailUseCase;
import com.gresk.modules.overview.infrastructure.web.dto.SearchResponse;
import com.gresk.modules.overview.infrastructure.web.dto.ShowOverviewResponse;
import com.gresk.modules.overview.infrastructure.web.dto.ShowSuggestionResponse;
import com.gresk.modules.overview.infrastructure.web.dto.TourPerformanceResponse;
import com.gresk.modules.overview.infrastructure.web.dto.UnassignedResponse;
import com.gresk.modules.overview.infrastructure.web.mapper.OverviewWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Resumen", description = "Lo que la promotora ve reunido: el expediente de una producción, lo que falta por asignar y el buscador")
@RequiredArgsConstructor
public class OverviewController {

    private final GetShowOverviewUseCase getShowOverview;
    private final GetUnassignedQueueUseCase getUnassignedQueue;
    private final SearchPromoterDataUseCase searchPromoterData;
    private final SuggestShowsForEmailUseCase suggestShowsForEmail;
    private final GetArtistTourHistoryUseCase getArtistTourHistory;
    private final OverviewWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/shows/{showId}/overview")
    @Operation(summary = "Expediente de una producción",
            description = "Contratos, los 50 últimos correos, pagos, rider, tareas y qué le falta para el siguiente paso. Lo que falta solo avisa: no impide darlo.")
    @ApiResponse(responseCode = "200", description = "El expediente")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ShowOverviewResponse showOverview(@PathVariable UUID showId) {
        return mapper.toResponse(getShowOverview.execute(showId, security.currentUserId()));
    }

    @GetMapping("/unassigned")
    @Operation(summary = "Sin asignar", description = "Los 100 últimos correos y contratos que no están en una producción ni son generales, y cuántos hay.")
    @ApiResponse(responseCode = "200", description = "Lo más reciente primero")
    public UnassignedResponse unassigned() {
        return mapper.toResponse(getUnassignedQueue.execute(security.currentUserId()));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar en todo", description = "Producciones, artistas, contratos y correos propios: hasta 5 de cada.")
    @ApiResponse(responseCode = "200", description = "Con menos de 2 letras, vacío")
    @ApiResponse(responseCode = "400", description = "Falta el texto")
    public SearchResponse search(@Parameter(description = "Se busca tal cual, sin distinguir mayúsculas", example = "apolo") @RequestParam String q) {
        return mapper.toResponse(searchPromoterData.execute(security.currentUserId(), q));
    }

    @GetMapping("/promoters/me/emails/{emailId}/suggested-shows")
    @Operation(summary = "Producciones sugeridas para un correo",
            description = "Hasta tres, por los nombres que menciona (producción, artistas y sala). No lo asigna.")
    @ApiResponse(responseCode = "200", description = "La más probable primero; vacío si ninguna encaja")
    @ApiResponse(responseCode = "404", description = "El correo no existe o es de otra promotora")
    public List<ShowSuggestionResponse> suggestedShows(@PathVariable UUID emailId) {
        return suggestShowsForEmail.execute(emailId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/artists/{artistId}/tour-history")
    @Operation(summary = "Ver cómo fueron los conciertos de un artista conmigo", description = "Los terminados, los más recientes primero.")
    @ApiResponse(responseCode = "200", description = "Hasta 500 conciertos, vacío si no hay")
    @ApiResponse(responseCode = "404", description = "El artista no existe o no es mío")
    public List<TourPerformanceResponse> tourHistory(@PathVariable UUID artistId) {
        return getArtistTourHistory.execute(artistId, security.currentUserId()).stream().map(TourPerformanceResponse::of).toList();
    }
}
