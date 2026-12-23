package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.domain.exception.SubstitutionNotProposedException;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;

import java.util.UUID;

/**
 * Un ítem del rider: lo que se pide y cómo se está resolviendo.
 *
 * @param equivalence alternativa propuesta; {@code null} si no hay
 */
public record RiderLineItem(UUID id, LineItemRequest request, FulfillmentSource fulfillmentSource, EquipmentEquivalence equivalence) {

    public static RiderLineItem of(LineItemRequest request) {
        return new RiderLineItem(UUID.randomUUID(), request, FulfillmentSource.UNRESOLVED, null);
    }

    /** Si pasa a pedir otra cosa, la alternativa propuesta ya no vale. */
    RiderLineItem change(LineItemRequest changed) {
        return new RiderLineItem(id, changed, fulfillmentSource, request.asksForSameThing(changed) ? equivalence : null);
    }

    RiderLineItem fulfilledBy(FulfillmentSource source) {
        return new RiderLineItem(id, request, source, equivalence);
    }

    RiderLineItem propose(String alternative, EquipmentEquivalence.ProposedBy proposedBy, String notes) {
        return new RiderLineItem(id, request, fulfillmentSource,
                EquipmentEquivalence.propose(request.description(), alternative, proposedBy, notes));
    }

    RiderLineItem decide(boolean approve) {
        if (equivalence == null) throw new SubstitutionNotProposedException(id);
        return new RiderLineItem(id, request, fulfillmentSource, equivalence.decide(approve));
    }
}
