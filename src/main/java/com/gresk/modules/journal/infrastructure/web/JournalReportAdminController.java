package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.usecase.ModerateJournalReportsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/journal-reports")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin - reportes del diario")
public class JournalReportAdminController {

    private final ModerateJournalReportsUseCase moderateJournalReportsUseCase;
    private final JournalEntryResponseMapper    mapper;

    @GetMapping
    @Operation(summary = "Entradas con reportes sin revisar")
    public ResponseEntity<List<ReportedJournalEntryResponse>> pending() {
        return ResponseEntity.ok(moderateJournalReportsUseCase.pending().stream()
                .map(r -> new ReportedJournalEntryResponse(
                        mapper.toResponse(r.entry()), r.authorName(),
                        r.report().reportCount(), r.report().firstReportedAt().toString()))
                .toList());
    }

    @PostMapping("/{entryId}/remove")
    @Operation(summary = "Retirar la entrada: deja de verse para todos salvo su autor")
    public ResponseEntity<Void> remove(@PathVariable String entryId, @AuthenticationPrincipal String adminId) {
        moderateJournalReportsUseCase.resolve(entryId, true, adminId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{entryId}/dismiss")
    @Operation(summary = "Descartar los reportes: la entrada se sigue viendo")
    public ResponseEntity<Void> dismiss(@PathVariable String entryId, @AuthenticationPrincipal String adminId) {
        moderateJournalReportsUseCase.resolve(entryId, false, adminId);
        return ResponseEntity.noContent().build();
    }
}
