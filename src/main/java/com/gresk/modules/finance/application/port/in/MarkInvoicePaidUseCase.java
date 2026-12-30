package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.Invoice;

import java.util.UUID;

/** Marca una factura como cobrada o, si es una rectificativa, como devuelta. */
public interface MarkInvoicePaidUseCase {

    Invoice execute(UUID invoiceId, UUID promoterId);
}
