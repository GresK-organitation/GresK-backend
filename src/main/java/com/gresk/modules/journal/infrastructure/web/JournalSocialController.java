package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.port.in.ListEventJournalUseCase;
import com.gresk.modules.journal.application.port.in.ListFollowingJournalUseCase;
import com.gresk.modules.journal.application.port.in.ReportJournalEntryUseCase;
import com.gresk.modules.journal.infrastructure.web.dto.AuthoredJournalEntryResponse;
import com.gresk.modules.journal.infrastructure.web.mapper.JournalWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journal")
@Tag(name = "Diario de mi gente", description = "Fotos y vídeos de las personas a las que sigo, y reportes")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class JournalSocialController {

    private final ListFollowingJournalUseCase listFollowing;
    private final ListEventJournalUseCase listByEvent;
    private final ReportJournalEntryUseCase reportEntry;
    private final JournalWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/following")
    @Operation(summary = "Fotos y vídeos de la gente a la que sigo", description = "De los últimos 30 días y, como mucho, 100 entradas.")
    @ApiResponse(responseCode = "200", description = "Las entradas, la última escrita primero")
    public List<AuthoredJournalEntryResponse> following() {
        return listFollowing.execute(security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Fotos y vídeos de un concierto", description = "Los míos y los de la gente a la que sigo. Como mucho, 50 entradas.")
    @ApiResponse(responseCode = "200", description = "Las entradas, la última escrita primero")
    public List<AuthoredJournalEntryResponse> event(@PathVariable UUID eventId) {
        return listByEvent.execute(eventId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/entries/{id}/reports")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reportar una entrada", description = "Deja de salirme en las listas y la revisa un administrador. Repetirlo no cambia nada.")
    @ApiResponse(responseCode = "204", description = "Reportada")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    @ApiResponse(responseCode = "422", description = "Es mía")
    public void report(@PathVariable UUID id) {
        reportEntry.execute(id, security.currentUserId());
    }
}
