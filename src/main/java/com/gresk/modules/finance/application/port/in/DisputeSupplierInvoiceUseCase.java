package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.SupplierInvoice;

import java.util.UUID;

/** Marca una factura sin pagar como en disputa. */
public interface DisputeSupplierInvoiceUseCase {

    SupplierInvoice execute(UUID invoiceId, UUID promoterId, String reason);
}
