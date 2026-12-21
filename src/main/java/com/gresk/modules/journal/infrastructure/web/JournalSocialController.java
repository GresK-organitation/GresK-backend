package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.usecase.ListEventJournalUseCase;
import com.gresk.modules.journal.application.usecase.ListFollowingJournalUseCase;
import com.gresk.modules.journal.application.usecase.ReportJournalEntryUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/journal")
@RequiredArgsConstructor
@Tag(name = "Journal - social", description = "Fotos del diario de la gente que sigues y reportes")
public class JournalSocialController {

    private final ListFollowingJournalUseCase listFollowingJournalUseCase;
    private final ListEventJournalUseCase     listEventJournalUseCase;
    private final ReportJournalEntryUseCase   reportJournalEntryUseCase;
    private final JournalEntryResponseMapper  mapper;

    @GetMapping("/following")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Entradas públicas con fotos o vídeos de las personas a las que sigues (últimos 30 días)")
    public ResponseEntity<List<FollowingJournalEntryResponse>> following(@AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(listFollowingJournalUseCase.execute(userId).stream()
                .map(f -> new FollowingJournalEntryResponse(mapper.toResponse(f.entry()), f.authorName()))
                .toList());
    }

    @GetMapping("/events/{eventId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Fotos y vídeos de un concierto: los tuyos y los de las personas a las que sigues")
    public ResponseEntity<List<FollowingJournalEntryResponse>> event(@PathVariable String eventId,
                                                                     @AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(listEventJournalUseCase.execute(eventId, userId).stream()
                .map(f -> new FollowingJournalEntryResponse(mapper.toResponse(f.entry()), f.authorName()))
                .toList());
    }

    @PostMapping("/entries/{id}/reports")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Reportar una entrada pública (idempotente)")
    public ResponseEntity<Void> report(@PathVariable String id, @AuthenticationPrincipal String userId) {
        reportJournalEntryUseCase.execute(id, userId);
        return ResponseEntity.noContent().build();
    }
}
