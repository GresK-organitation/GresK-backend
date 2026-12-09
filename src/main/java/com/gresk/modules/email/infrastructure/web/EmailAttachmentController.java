package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.dto.ShowDocument;
import com.gresk.modules.email.application.usecase.*;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.infrastructure.web.dto.DownloadUrlResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailAttachmentResponse;
import com.gresk.modules.email.infrastructure.web.dto.ReviewAttachmentRequest;
import com.gresk.shared.domain.port.out.FileStoragePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Adjuntos de los emails: listado, descarga por URL firmada y validación por la promotora. */
@Tag(name = "Email Attachments", description = "Documentos adjuntos a los emails y su validación")
@RestController
@RequestMapping("/api/v1/promoters/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class EmailAttachmentController {

    private final ListEmailAttachmentsUseCase    listForEmail;
    private final ListShowDocumentsUseCase       listForShow;
    private final GetAttachmentDownloadUrlUseCase downloadUrl;
    private final ReviewEmailAttachmentUseCase   review;

    @Operation(summary = "Adjuntos de un email")
    @GetMapping("/emails/{emailId}/attachments")
    public ResponseEntity<List<EmailAttachmentResponse>> forEmail(@PathVariable UUID emailId,
                                                                  @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(listForEmail.execute(emailId, UUID.fromString(promoterId))
                .stream().map(a -> toResponse(a, null, null)).toList());
    }

    @Operation(summary = "Documentos de una producción",
            description = "Adjuntos de todos los emails vinculados a la producción, con su estado de validación.")
    @ApiResponse(responseCode = "404", description = "La producción no existe o no pertenece a la promotora")
    @GetMapping("/shows/{showId}/documents")
    public ResponseEntity<List<EmailAttachmentResponse>> forShow(@PathVariable UUID showId,
                                                                 @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(listForShow.execute(showId, UUID.fromString(promoterId)).stream()
                .map((ShowDocument d) -> toResponse(d.attachment(), d.emailSubject(), d.sender())).toList());
    }

    @Operation(summary = "URL firmada para descargar un adjunto",
            description = "Caduca a los pocos minutos; el fichero se descarga directamente del almacenamiento.")
    @GetMapping("/attachments/{attachmentId}/download-url")
    public ResponseEntity<DownloadUrlResponse> download(@PathVariable UUID attachmentId,
                                                        @AuthenticationPrincipal String promoterId) {
        FileStoragePort.SignedUrl url = downloadUrl.execute(attachmentId, UUID.fromString(promoterId));
        return ResponseEntity.ok(new DownloadUrlResponse(url.url(), url.expiresAt()));
    }

    @Operation(summary = "Aceptar o rechazar un adjunto",
            description = "Aceptar exige que el email esté vinculado a una producción y permite corregir el tipo.")
    @ApiResponse(responseCode = "409", description = "El email no está vinculado a una producción")
    @PatchMapping("/attachments/{attachmentId}/review")
    public ResponseEntity<EmailAttachmentResponse> review(@PathVariable UUID attachmentId,
                                                          @RequestBody @Valid ReviewAttachmentRequest request,
                                                          @AuthenticationPrincipal String promoterId) {
        UUID promoter = UUID.fromString(promoterId);
        EmailAttachment result = request.decision() == ReviewAttachmentRequest.Decision.ACCEPT
                ? review.accept(attachmentId, promoter, request.kind())
                : review.reject(attachmentId, promoter);
        return ResponseEntity.ok(toResponse(result, null, null));
    }

    private static EmailAttachmentResponse toResponse(EmailAttachment a, String subject, String sender) {
        return new EmailAttachmentResponse(
                a.getId().value(), a.getEmailId().value(), a.getFilename(), a.getMimeType(), a.getSizeBytes(),
                a.getKind().name(), a.getReviewStatus().name(), a.getReviewedAt(), a.getCreatedAt(), a.getBlockReason(),
                subject, sender);
    }
}
