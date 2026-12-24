package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.email.api.EmailAttachmentApi;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Pone como factura de un gasto un fichero que llegó en un correo de su producción. */
@Component
@RequiredArgsConstructor
class EmailInvoices {

    private final EmailAttachmentApi attachments;

    /** @param attachmentId si es {@code null} o es la que ya tiene, no cambia nada */
    void attach(Expense expense, UUID attachmentId) {
        if (attachmentId == null || attachmentId.equals(expense.getEmailAttachmentId())) return;
        String name = attachments.findNameInShow(attachmentId, expense.getShowId(), expense.getPromoterId().value())
                .orElseThrow(() -> new InvalidExpenseException("Ese adjunto no es de esta producción."));
        expense.attach(ExpenseDocument.received(attachmentId, name));
    }
}
