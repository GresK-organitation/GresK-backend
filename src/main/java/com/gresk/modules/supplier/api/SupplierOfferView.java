package com.gresk.modules.supplier.api;

import com.gresk.shared.domain.valueobject.Money;

import java.util.UUID;

/** Un precio del catálogo de un proveedor. */
public record SupplierOfferView(UUID supplierId, String supplierName, UUID catalogItemId, String itemName, Money unitPrice) {}
