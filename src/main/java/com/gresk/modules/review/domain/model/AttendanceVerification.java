package com.gresk.modules.review.domain.model;

/**
 * Solo TICKET_VERIFIED pondera en EventRatingStats — evita que reseñas sin
 * asistencia real (o con tickets nunca canjeados) infeccionen la media
 * pública de un evento.
 */
public enum AttendanceVerification {
    TICKET_VERIFIED,
    /** Solo en reseñas antiguas: antes se podía valorar sin que la entrada se hubiera escaneado. */
    UNVERIFIED
}
