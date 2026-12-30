package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.IssueInvoiceCommand;
import com.gresk.modules.finance.domain.model.Invoice;

/** Emite una factura con el siguiente número de su serie. */
public interface IssueInvoiceUseCase {

    Invoice execute(IssueInvoiceCommand command);
}
