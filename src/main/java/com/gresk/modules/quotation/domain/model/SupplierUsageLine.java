package com.gresk.modules.quotation.domain.model;

import com.gresk.shared.domain.valueobject.Money;

import java.time.Instant;
import java.util.UUID;

/** Una línea de cotización que pone un proveedor, y de qué concierto es. */
public record SupplierUsageLine(UUID eventId, String eventTitle, Instant eventDate, String description, int quantity, Money unitCost) {

    public Money subtotal() {
        return unitCost.multiply(quantity);
    }
}
