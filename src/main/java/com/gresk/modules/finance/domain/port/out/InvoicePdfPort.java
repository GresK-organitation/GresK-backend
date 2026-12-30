package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.Invoice;

public interface InvoicePdfPort {

    byte[] render(Invoice invoice);
}
