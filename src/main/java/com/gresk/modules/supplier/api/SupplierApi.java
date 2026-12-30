package com.gresk.modules.supplier.api;

import java.util.Map;
import java.util.UUID;

/** Lo que otros módulos necesitan del directorio de proveedores. */
public interface SupplierApi {

    /**
     * El precio más bajo de cada categoría entre los proveedores activos de la promotora que la tienen como especialidad.
     * Las categorías sin ningún precio en esa moneda no salen.
     */
    Map<SupplierCategory, SupplierOfferView> findCheapestOffers(UUID promoterId, String currency);

    /**
     * Un precio concreto de un proveedor con el que se puede contar.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException     {@code SUPPLIER_NOT_FOUND} si no existe o es de otra promotora;
     *                                                                 {@code CATALOG_ITEM_NOT_FOUND} si ese precio no es suyo
     * @throws com.gresk.shared.domain.exception.BusinessRuleException {@code SUPPLIER_INACTIVE} si está de baja
     */
    SupplierOfferView getOffer(UUID supplierId, UUID catalogItemId, UUID promoterId);
}
