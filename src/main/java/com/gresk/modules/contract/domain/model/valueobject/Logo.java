package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.shared.domain.id.PromoterId;

import java.util.UUID;

/** Una imagen de la promotora. No cambia nunca: subir otra crea un logo nuevo, y los contratos antiguos conservan el suyo. */
public record Logo(UUID id, PromoterId promoterId, byte[] content, String contentType) {

    public static Logo create(PromoterId promoterId, byte[] content, String contentType) {
        return new Logo(UUID.randomUUID(), promoterId, content, contentType);
    }
}
