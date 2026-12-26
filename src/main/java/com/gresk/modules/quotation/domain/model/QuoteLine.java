package com.gresk.modules.quotation.domain.model;

import com.gresk.modules.quotation.domain.model.valueobject.RiderItemReference;
import com.gresk.modules.quotation.domain.model.valueobject.RiderType;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.shared.domain.valueobject.Money;

import java.util.UUID;

/**
 * Un ítem del rider tal como estaba al cotizar, y lo que cuesta.
 *
 * @param assignment {@code null} mientras nadie lo pone; entonces cuenta cero
 */
public record QuoteLine(UUID id, RiderItemReference source, RiderItemCategory category, String description, int quantity,
                        FulfillmentSource fulfillmentSource, SupplierAssignment assignment) {

    /** Nace sin proveedor: lo elige la promotora. */
    public static QuoteLine from(UUID riderId, RiderView.Item item) {
        return new QuoteLine(UUID.randomUUID(), new RiderItemReference(RiderType.of(item.category()), riderId, item.id()), item.category(),
                item.description(), item.quantity(), item.fulfillmentSource(), null);
    }

    QuoteLine assignedTo(SupplierAssignment changed) {
        return new QuoteLine(id, source, category, description, quantity, fulfillmentSource, changed);
    }

    /** Precio por cantidad, sea cual sea la unidad por la que cobra el proveedor. */
    public Money subtotal(String currency) {
        return assignment == null ? Money.zero(currency) : assignment.unitCost().multiply(quantity);
    }
}
