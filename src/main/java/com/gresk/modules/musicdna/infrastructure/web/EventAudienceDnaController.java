package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.application.port.in.GetEventAudienceDnaUseCase;
import com.gresk.modules.musicdna.infrastructure.web.dto.AudienceDnaInsightResponse;
import com.gresk.modules.musicdna.infrastructure.web.mapper.MusicDnaWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "ADN musical del público", description = "Cómo es el público de un concierto, para su promotora")
public class EventAudienceDnaController {

    private final GetEventAudienceDnaUseCase getAudience;
    private final SecurityContextService security;
    private final MusicDnaWebMapper mapper;

    @GetMapping("/api/v1/events/{eventId}/music-dna-insights")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "El ADN musical medio de quienes entraron en un concierto propio")
    @ApiResponse(responseCode = "200", description = "Las medias, o `sufficientData: false` si hay muy pocos asistentes")
    @ApiResponse(responseCode = "404", description = "El concierto no existe o es de otra promotora")
    public AudienceDnaInsightResponse getInsights(@PathVariable UUID eventId) {
        return mapper.toResponse(getAudience.execute(eventId, security.currentUserId()));
    }
}
