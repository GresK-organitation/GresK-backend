package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.port.in.GetAttachmentDownloadUrlUseCase;
import com.gresk.modules.email.application.port.in.ListEmailAttachmentsUseCase;
import com.gresk.modules.email.application.port.in.ListShowDocumentsUseCase;
import com.gresk.modules.email.application.port.in.ReviewEmailAttachmentUseCase;
import com.gresk.modules.email.infrastructure.web.dto.DownloadUrlResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailAttachmentResponse;
import com.gresk.modules.email.infrastructure.web.dto.ReviewAttachmentRequest;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Adjuntos de los emails", description = "Los ficheros que llegan por correo y su revisión")
public class EmailAttachmentController {

    private final ListEmailAttachmentsUseCase listOfEmail;
    private final ListShowDocumentsUseCase listOfShow;
    private final GetAttachmentDownloadUrlUseCase getDownloadUrl;
    private final ReviewEmailAttachmentUseCase review;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/emails/{emailId}/attachments")
    @Operation(summary = "Los adjuntos de un correo", description = "Todos: los que caben en un correo. Uno `BLOCKED` no se ha guardado por seguridad.")
    @ApiResponse(responseCode = "200", description = "Los adjuntos")
    @ApiResponse(responseCode = "404", description = "El correo no existe o es de otra promotora")
    public List<EmailAttachmentResponse> ofEmail(@PathVariable UUID emailId) {
        return listOfEmail.execute(emailId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/shows/{showId}/documents")
    @Operation(summary = "Los documentos de una producción", description = "Los adjuntos de todos sus correos, el más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de documentos")
    @ApiResponse(responseCode = "404", description = "La producción no existe o es de otra promotora")
    public PageResponse<EmailAttachmentResponse> ofShow(@PathVariable UUID showId, @RequestParam(defaultValue = "0") int page,
                                                        @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listOfShow.execute(showId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/attachments/{attachmentId}/download-url")
    @Operation(summary = "Enlace para descargar un adjunto", description = "Caduca a los cinco minutos y va directo al almacenamiento.")
    @ApiResponse(responseCode = "200", description = "El enlace")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Está bloqueado por seguridad")
    public DownloadUrlResponse downloadUrl(@PathVariable UUID attachmentId) {
        FileStoragePort.SignedUrl link = getDownloadUrl.execute(attachmentId, security.currentUserId());
        return new DownloadUrlResponse(link.url(), link.expiresAt());
    }

    @PatchMapping("/attachments/{attachmentId}/review")
    @Operation(summary = "Aceptar o rechazar un adjunto", description = "Al aceptarlo se puede corregir de qué tipo es.")
    @ApiResponse(responseCode = "200", description = "El adjunto, ya revisado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Su correo no está en ninguna producción o está bloqueado por seguridad")
    public EmailAttachmentResponse review(@PathVariable UUID attachmentId, @Valid @RequestBody ReviewAttachmentRequest request) {
        UUID promoterId = security.currentUserId();
        return mapper.toResponse(switch (request.decision()) {
            case ACCEPT -> review.accept(attachmentId, promoterId, request.kind());
            case REJECT -> review.reject(attachmentId, promoterId);
        });
    }
}
