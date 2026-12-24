package com.gresk.modules.expense.application.port.in;

import java.util.UUID;

/** Un enlace temporal a la factura de un gasto o al contrato firmado de un artista. */
public interface GetExpenseDocumentUrlUseCase {

    String execute(UUID showId, UUID expenseId, UUID promoterId);
}
