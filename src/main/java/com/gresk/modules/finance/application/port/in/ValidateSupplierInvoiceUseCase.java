package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.SupplierInvoice;

import java.util.UUID;

/** Da por buena una factura pendiente de revisar. */
public interface ValidateSupplierInvoiceUseCase {

    SupplierInvoice execute(UUID invoiceId, UUID promoterId);
}
