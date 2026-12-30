package com.gresk.modules.supplier.domain.model;

import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;

import java.util.UUID;

/** Un precio del catálogo de un proveedor. */
public record CatalogItem(UUID id, CatalogItemDetails details, boolean active) {

    static CatalogItem create(CatalogItemDetails details) {
        return new CatalogItem(UUID.randomUUID(), details, true);
    }
}
