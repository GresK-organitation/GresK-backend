package com.gresk.modules.expense.application.port.in;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

/** Subir la factura de un gasto. */
public interface AttachExpenseDocumentUseCase {

    void execute(UUID showId, UUID expenseId, UUID promoterId, FileUpload file);
}
