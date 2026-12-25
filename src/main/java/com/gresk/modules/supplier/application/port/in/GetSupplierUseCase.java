package com.gresk.modules.supplier.application.port.in;

import com.gresk.modules.supplier.domain.model.Supplier;

import java.util.UUID;

/** Un proveedor de la promotora, con su catálogo. */
public interface GetSupplierUseCase {

    /** @throws com.gresk.modules.supplier.domain.exception.SupplierNotFoundException si no existe o es de otra promotora */
    Supplier execute(UUID supplierId, UUID promoterId);
}
