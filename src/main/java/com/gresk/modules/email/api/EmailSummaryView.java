package com.gresk.modules.email.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Un correo en una línea, sin su contenido.
 *
 * @param classification   el nombre de su tipo; {@code null} si todavía no se ha clasificado
 * @param processingStatus el nombre de su estado
 */
public record EmailSummaryView(UUID id, String subject, String fromName, String fromAddress, String classification, String processingStatus,
                               Instant receivedAt) {}
