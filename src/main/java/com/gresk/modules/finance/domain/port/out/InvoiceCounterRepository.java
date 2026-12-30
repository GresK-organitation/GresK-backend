package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.InvoiceCounter;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.shared.domain.id.PromoterId;

/** Por dónde va cada serie. Va en la misma transacción que la factura: si no se guarda, el número tampoco se gasta. */
public interface InvoiceCounterRepository {

    /** El contador, a cero si es la primera. Nadie más puede sacar un número de esa serie hasta que acabe la transacción. */
    InvoiceCounter lock(PromoterId promoterId, InvoiceSeries series, int year);

    void save(InvoiceCounter counter);
}
