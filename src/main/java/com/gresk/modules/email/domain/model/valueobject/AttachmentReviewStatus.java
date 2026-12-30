package com.gresk.modules.email.domain.model.valueobject;

/** Validación de un adjunto por la promotora antes de darlo por bueno en la ficha de la producción. */
public enum AttachmentReviewStatus {
    PENDING_REVIEW,
    ACCEPTED,
    REJECTED,
    /** Bloqueado por seguridad (formato no permitido, contenido que no corresponde o malware): no se puede abrir. */
    BLOCKED
}
