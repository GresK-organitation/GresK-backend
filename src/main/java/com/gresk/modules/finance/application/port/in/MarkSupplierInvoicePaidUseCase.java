package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.SupplierInvoice;

import java.util.UUID;

/** Marca como pagada una factura validada. */
public interface MarkSupplierInvoicePaidUseCase {

    SupplierInvoice execute(UUID invoiceId, UUID promoterId);
}
