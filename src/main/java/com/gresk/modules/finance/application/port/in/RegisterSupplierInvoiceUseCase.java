package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.RegisterSupplierInvoiceCommand;
import com.gresk.modules.finance.domain.model.SupplierInvoice;

/** Registra una factura recibida y la compara con el presupuesto. */
public interface RegisterSupplierInvoiceUseCase {

    SupplierInvoice execute(RegisterSupplierInvoiceCommand command);
}
