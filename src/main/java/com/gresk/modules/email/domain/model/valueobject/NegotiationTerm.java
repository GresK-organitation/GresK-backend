package com.gresk.modules.email.domain.model.valueobject;

import java.time.Instant;
import java.util.UUID;

/**
 * Condición vigente de una negociación (caché, alquiler de sala, fecha…).
 *
 * @param key           identificador estable en snake_case para poder seguir su evolución entre mensajes
 * @param status        PROPOSED (sobre la mesa) o AGREED (aceptado por ambas partes)
 * @param proposedBy    PROMOTORA o CONTRAPARTE (sala, artista, manager…); null si no consta
 * @param sourceEmailId email donde aparece este valor
 */
public record NegotiationTerm(String key, String label, String value, String status,
                              String proposedBy, UUID sourceEmailId, Instant updatedAt) {}
