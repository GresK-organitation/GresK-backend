package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.Invoice;

import java.util.UUID;

/** Emite la rectificativa que deja una factura a cero. La original no se toca. */
public interface RectifyInvoiceUseCase {

    Invoice execute(UUID invoiceId, UUID promoterId, String reason);
}
