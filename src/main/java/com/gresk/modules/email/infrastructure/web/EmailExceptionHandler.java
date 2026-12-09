package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.domain.exception.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = {
        EmailPanelController.class,
        EmailRiderController.class,
        EmailAttachmentController.class,
        EmailNegotiationController.class,
        DraftReplyController.class,
        GmailOAuthController.class
})
public class EmailExceptionHandler {

    @ExceptionHandler({EmailMessageNotFoundException.class,
                       EmailAttachmentNotFoundException.class,
                       DraftReplyNotFoundException.class,
                       RiderVersionNotFoundException.class,
                       EventNotOwnedException.class,
                       ShowNotOwnedException.class})
    ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(InvalidLinkRequestException.class)
    ResponseEntity<Map<String, String>> handleInvalidLink(InvalidLinkRequestException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ForbiddenEmailOperationException.class)
    ResponseEntity<Map<String, String>> handleForbidden(ForbiddenEmailOperationException ex) {
        return ResponseEntity.status(403).body(Map.of("error", ex.getMessage()));
    }

    /** Transición de estado inválida (p. ej. aprobar un borrador ya enviado) → 409. */
    @ExceptionHandler(InvalidDraftReplyStatusException.class)
    ResponseEntity<Map<String, String>> handleConflict(InvalidDraftReplyStatusException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    /** Estado no válido para la operación (reprocesar un correo ya procesado, Gmail no conectado) → 409. */
    @ExceptionHandler({InvalidEmailStateException.class, GmailNotConnectedException.class})
    ResponseEntity<Map<String, String>> handleStateConflict(RuntimeException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(AttachmentRejectedException.class)
    ResponseEntity<Map<String, String>> handleAttachmentRejected(AttachmentRejectedException ex) {
        return ResponseEntity.status(422).body(Map.of("error", ex.getMessage()));
    }

    /** Sin veredicto del antivirus no se adjunta ni se guarda nada. */
    @ExceptionHandler(ScannerUnavailableException.class)
    ResponseEntity<Map<String, String>> handleScannerDown(ScannerUnavailableException ex) {
        return ResponseEntity.status(503).body(Map.of("error",
                "No se pudo revisar el archivo con el antivirus. Inténtalo de nuevo en unos minutos."));
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String, String>> handleTooLarge() {
        return ResponseEntity.status(413).body(Map.of("error", "Los archivos superan el tamaño máximo permitido."));
    }

    @ExceptionHandler(NegotiationFailedException.class)
    ResponseEntity<Map<String, String>> handleNegotiationFailed(NegotiationFailedException ex) {
        return ResponseEntity.status(502).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(EmailSendFailedException.class)
    ResponseEntity<Map<String, String>> handleSendFailed(EmailSendFailedException ex) {
        return ResponseEntity.status(502).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(400).body(Map.of("error", ex.getMessage()));
    }
}
