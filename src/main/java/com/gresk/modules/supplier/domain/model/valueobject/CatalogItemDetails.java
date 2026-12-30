package com.gresk.modules.supplier.domain.model.valueobject;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.exception.InvalidSupplierException;
import com.gresk.shared.domain.valueobject.Money;

/**
 * Lo que se ofrece y a qué precio.
 *
 * @param leadTimeDays días de antelación con los que hay que pedirlo; {@code null} si no se sabe
 */
public record CatalogItemDetails(SupplierCategory category, String name, Money unitPrice, PricingUnit pricingUnit, Integer leadTimeDays, String notes) {

    public CatalogItemDetails {
        if (category == null || unitPrice == null || pricingUnit == null) {
            throw new InvalidSupplierException("Un precio del catálogo necesita categoría, importe y unidad.");
        }
        if (name == null || name.isBlank()) throw new InvalidSupplierException("Un precio del catálogo necesita un nombre.");
        if (leadTimeDays != null && leadTimeDays < 0) throw new InvalidSupplierException("Los días de antelación no pueden ser negativos.");
        name = name.trim();
    }
}
