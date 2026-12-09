package com.gresk.modules.overview.infrastructure.web;

import com.gresk.modules.overview.application.*;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.SearchRows;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.UnassignedRows;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Overview", description = "Expediente de producción, cola 'Sin asignar' y búsqueda global")
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('PROMOTER')")
@RequiredArgsConstructor
public class OverviewController {

    private final ShowOverviewUseCase       showOverview;
    private final UnassignedQueueUseCase    unassigned;
    private final GlobalSearchUseCase       search;
    private final SuggestShowsForEmailUseCase suggestShows;

    @Operation(summary = "Expediente de una producción",
            description = "Contratos, emails, pagos, rider, tareas y qué le falta para el siguiente paso.")
    @GetMapping("/shows/{showId}/overview")
    public ResponseEntity<ShowOverviewUseCase.Overview> showOverview(@PathVariable UUID showId,
                                                                      @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(showOverview.execute(showId, UUID.fromString(promoterId)));
    }

    @Operation(summary = "Cola 'Sin asignar'",
            description = "Emails y contratos pendientes de vincular a una producción o de marcar como generales.")
    @GetMapping("/unassigned")
    public ResponseEntity<UnassignedRows> unassigned(@AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(unassigned.execute(UUID.fromString(promoterId)));
    }

    @Operation(summary = "Búsqueda global", description = "Mínimo 2 caracteres; hasta 5 resultados por grupo.")
    @GetMapping("/search")
    public ResponseEntity<SearchRows> search(@RequestParam("q") String q,
                                             @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(search.execute(UUID.fromString(promoterId), q));
    }

    @Operation(summary = "Producciones sugeridas para un email",
            description = "Heurística por nombre del show, artistas y sala; solo sugiere, no vincula.")
    @GetMapping("/promoters/me/emails/{emailId}/suggested-shows")
    public ResponseEntity<List<Suggestion>> suggestedShows(@PathVariable UUID emailId,
                                                            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(suggestShows.execute(emailId, UUID.fromString(promoterId)));
    }

    @ExceptionHandler({ShowOverviewUseCase.ShowNotFoundException.class, SuggestShowsForEmailUseCase.EmailNotFoundException.class})
    ResponseEntity<Map<String, String>> notFound(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }
}
