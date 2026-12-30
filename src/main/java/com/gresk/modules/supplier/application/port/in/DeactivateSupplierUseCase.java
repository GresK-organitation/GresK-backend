package com.gresk.modules.supplier.application.port.in;

import com.gresk.modules.supplier.domain.model.Supplier;

import java.util.UUID;

/** Da de baja a un proveedor: sigue en el directorio, pero ya no se le puede asignar nada. */
public interface DeactivateSupplierUseCase {

    /** @throws com.gresk.modules.supplier.domain.exception.SupplierNotFoundException si no existe o es de otra promotora */
    Supplier execute(UUID supplierId, UUID promoterId);
}
