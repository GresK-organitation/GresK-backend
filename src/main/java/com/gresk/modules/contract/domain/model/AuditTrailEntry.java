package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.shared.domain.id.ContractId;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Una línea del registro de un contrato. Es la prueba de qué pasó si hay una disputa: se añade y ya no se cambia ni se borra, y la
 * base de datos también lo impide.
 *
 * @param actor    quién lo hizo: el id de la promotora
 * @param metadata datos del momento, como a qué correo se envió
 */
public record AuditTrailEntry(UUID id, ContractId contractId, AuditAction action, String actor, Instant occurredAt,
                              Map<String, Object> metadata) {

    public AuditTrailEntry {
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    public static AuditTrailEntry now(ContractId contractId, AuditAction action, String actor, Map<String, Object> metadata) {
        return new AuditTrailEntry(UUID.randomUUID(), contractId, action, actor, Instant.now(), metadata);
    }
}
