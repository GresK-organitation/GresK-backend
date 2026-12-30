package com.gresk.modules.supplier.application.port.in;

import com.gresk.modules.supplier.application.command.RegisterSupplierCommand;
import com.gresk.modules.supplier.domain.model.Supplier;

import java.util.UUID;

/** Añade un proveedor al directorio de la promotora, todavía sin precios. */
public interface RegisterSupplierUseCase {

    Supplier execute(UUID promoterId, RegisterSupplierCommand command);
}
