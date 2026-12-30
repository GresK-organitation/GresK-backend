package com.gresk.modules.email.infrastructure.web.dto;

import com.gresk.modules.email.domain.model.valueobject.RiderDiff;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * @param diffFromPrev qué cambia respecto a la versión anterior; null en la primera
 * @param createdBy    AI si se sacó de un correo, MANUAL si la escribió la promotora
 * @param confirmedAt  null si es una propuesta de la IA que la promotora todavía no ha dado por buena
 */
public record RiderVersionResponse(UUID id, UUID eventId, int versionNumber, UUID sourceEmailId, Map<String, Object> riderData, RiderDiff diffFromPrev,
                                   String createdBy, String notes, Instant createdAt, Instant confirmedAt) {}
