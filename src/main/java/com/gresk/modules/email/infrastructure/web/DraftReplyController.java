package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.command.ApproveDraftReplyCommand;
import com.gresk.modules.email.application.port.in.ApproveDraftReplyUseCase;
import com.gresk.modules.email.application.port.in.DiscardDraftUseCase;
import com.gresk.modules.email.application.port.in.EditDraftUseCase;
import com.gresk.modules.email.application.port.in.GetDraftUseCase;
import com.gresk.modules.email.application.port.in.ListPendingDraftsUseCase;
import com.gresk.modules.email.infrastructure.web.dto.ApproveDraftRequest;
import com.gresk.modules.email.infrastructure.web.dto.DraftDetailResponse;
import com.gresk.modules.email.infrastructure.web.dto.DraftReplyResponse;
import com.gresk.modules.email.infrastructure.web.dto.EditDraftRequest;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters/me/drafts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Borradores", description = "Respuestas que propone la IA. Ninguna se envía sin que la promotora la apruebe")
public class DraftReplyController {

    private final ListPendingDraftsUseCase listPending;
    private final GetDraftUseCase getDraft;
    private final EditDraftUseCase editDraft;
    private final ApproveDraftReplyUseCase approveDraft;
    private final DiscardDraftUseCase discardDraft;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Los borradores por revisar", description = "El más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de borradores")
    public PageResponse<DraftReplyResponse> pending(@RequestParam(defaultValue = "0") int page,
                                                    @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listPending.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{draftId}")
    @Operation(summary = "Un borrador y el correo al que contesta")
    @ApiResponse(responseCode = "200", description = "El borrador")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public DraftDetailResponse detail(@PathVariable UUID draftId) {
        return mapper.toResponse(getDraft.execute(draftId, security.currentUserId()));
    }

    @PutMapping("/{draftId}")
    @Operation(summary = "Cambiar el texto de un borrador")
    @ApiResponse(responseCode = "200", description = "El borrador, cambiado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya se ha enviado o descartado")
    public DraftReplyResponse edit(@PathVariable UUID draftId, @Valid @RequestBody EditDraftRequest request) {
        return mapper.toResponse(editDraft.execute(draftId, security.currentUserId(), request.body()));
    }

    @PostMapping("/{draftId}/approve")
    @Operation(summary = "Aprobar un borrador y enviarlo", description = "Sale del Gmail de la promotora. Si Gmail no lo envía, el borrador sigue por revisar.")
    @ApiResponse(responseCode = "200", description = "Enviado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya se ha enviado o descartado, o Gmail no está conectado")
    @ApiResponse(responseCode = "502", description = "Gmail no lo ha enviado")
    public DraftReplyResponse approve(@PathVariable UUID draftId, @Valid @RequestBody(required = false) ApproveDraftRequest request) {
        return mapper.toResponse(approveDraft.execute(
                new ApproveDraftReplyCommand(draftId, security.currentUserId(), request == null ? null : request.editedBody())));
    }

    @DeleteMapping("/{draftId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Descartar un borrador")
    @ApiResponse(responseCode = "204", description = "Descartado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya se ha enviado o descartado")
    public void discard(@PathVariable UUID draftId) {
        discardDraft.execute(draftId, security.currentUserId());
    }
}
