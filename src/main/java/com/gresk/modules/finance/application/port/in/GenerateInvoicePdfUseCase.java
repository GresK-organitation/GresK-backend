package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.InvoicePdf;

import java.util.UUID;

/** El PDF de una factura, con los datos del día en que se emitió. */
public interface GenerateInvoicePdfUseCase {

    InvoicePdf execute(UUID invoiceId, UUID promoterId);
}
