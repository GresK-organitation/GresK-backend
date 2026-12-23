package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.port.in.ListJournalReportsUseCase;
import com.gresk.modules.journal.application.port.in.ResolveJournalReportsUseCase;
import com.gresk.modules.journal.infrastructure.web.dto.ReportedJournalEntryResponse;
import com.gresk.modules.journal.infrastructure.web.mapper.JournalWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/journal-reports")
@Tag(name = "Administración: reportes del diario", description = "Entradas del diario que alguien ha reportado")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class JournalReportAdminController {

    private final ListJournalReportsUseCase listReports;
    private final ResolveJournalReportsUseCase resolveReports;
    private final JournalWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Entradas con reportes sin revisar", description = "La que lleva más tiempo esperando, primero.")
    @ApiResponse(responseCode = "200", description = "Una página de entradas")
    public PageResponse<ReportedJournalEntryResponse> pending(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listReports.execute(PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PostMapping("/{entryId}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar la entrada", description = "Deja de verse para todos menos para su autor.")
    @ApiResponse(responseCode = "204", description = "Retirada")
    @ApiResponse(responseCode = "404", description = "No tiene reportes sin revisar")
    public void remove(@PathVariable UUID entryId) {
        resolveReports.remove(entryId, security.currentUserId());
    }

    @PostMapping("/{entryId}/dismiss")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Descartar los reportes", description = "La entrada se sigue viendo.")
    @ApiResponse(responseCode = "204", description = "Descartados")
    @ApiResponse(responseCode = "404", description = "No tiene reportes sin revisar")
    public void dismiss(@PathVariable UUID entryId) {
        resolveReports.dismiss(entryId, security.currentUserId());
    }
}
