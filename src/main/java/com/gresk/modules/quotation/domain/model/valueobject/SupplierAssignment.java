package com.gresk.modules.quotation.domain.model.valueobject;

import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;

import java.util.UUID;

/**
 * Quién pone una línea y a cuánto. El precio es una copia del que tenía el catálogo al asignarlo.
 *
 * @param supplierId {@code null} si ese proveedor ya no existe
 */
public record SupplierAssignment(SupplierId supplierId, UUID catalogItemId, Money unitCost) {}
