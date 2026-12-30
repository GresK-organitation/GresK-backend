package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class CatalogItemNotFoundException extends NotFoundException {
    public CatalogItemNotFoundException(UUID catalogItemId) {
        super("CATALOG_ITEM_NOT_FOUND", "Catalog item not found: " + catalogItemId);
    }
}
