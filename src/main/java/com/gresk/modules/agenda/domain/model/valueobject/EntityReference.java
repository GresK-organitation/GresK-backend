package com.gresk.modules.agenda.domain.model.valueobject;

import java.util.Objects;
import java.util.UUID;

/** Algo de GresK de lo que trata una entrada. Es solo una nota: puede haber dejado de existir. */
public record EntityReference(LinkedEntityType type, UUID entityId) {

    public EntityReference {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(entityId, "entityId");
    }
}
