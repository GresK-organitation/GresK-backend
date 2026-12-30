package com.gresk.modules.supplier.application.port.in;

import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;

import java.util.UUID;

/** Añade un precio al catálogo de un proveedor. */
public interface AddCatalogItemUseCase {

    /** @throws com.gresk.modules.supplier.domain.exception.SupplierNotFoundException si no existe o es de otra promotora */
    CatalogItem execute(UUID supplierId, UUID promoterId, CatalogItemDetails details);
}
