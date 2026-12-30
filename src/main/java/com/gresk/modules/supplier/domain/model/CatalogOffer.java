package com.gresk.modules.supplier.domain.model;

import com.gresk.shared.domain.id.SupplierId;

/** Un precio del catálogo y de quién es. */
public record CatalogOffer(SupplierId supplierId, String supplierName, CatalogItem item) {}
