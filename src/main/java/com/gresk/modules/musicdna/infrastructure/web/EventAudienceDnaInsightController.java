package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.infrastructure.security.SecurityContextService;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.musicdna.application.usecase.GetEventAudienceDnaInsightsUseCase;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Music DNA B2B", description = "Perfil agregado de audiencia por evento, para promotoras")
public class EventAudienceDnaInsightController {

    private final GetEventAudienceDnaInsightsUseCase insightsUseCase;
    private final SecurityContextService              securityContextService;
    private final AudienceDnaInsightResponseMapper     mapper;

    @GetMapping("/api/v1/events/{eventId}/music-dna-insights")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Perfil agregado (ADN Musical) de los asistentes verificados a un evento propio")
    public ResponseEntity<AudienceDnaInsightResponse> getInsights(@PathVariable String eventId) {
        String promoterId = securityContextService.currentUserId().toString();
        AudienceDnaInsight insight = insightsUseCase.execute(EventId.of(eventId), promoterId);
        return ResponseEntity.ok(mapper.toResponse(insight));
    }
}
