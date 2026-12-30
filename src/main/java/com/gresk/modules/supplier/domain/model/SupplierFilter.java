package com.gresk.modules.supplier.domain.model;

import com.gresk.modules.supplier.api.SupplierCategory;

/** Qué proveedores se buscan. {@code category} y {@code city} vacías no filtran; la ciudad no distingue mayúsculas. */
public record SupplierFilter(SupplierCategory category, String city, boolean activeOnly) {

    public SupplierFilter {
        city = city == null || city.isBlank() ? null : city.trim();
    }
}
