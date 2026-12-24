package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.email.api.EmailAttachmentApi;
import com.gresk.modules.expense.application.port.in.GetExpenseDocumentUrlUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class GetExpenseDocumentUrlService implements GetExpenseDocumentUrlUseCase {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ContractApi contracts;
    private final EmailAttachmentApi emailAttachments;
    private final FileStoragePort storage;

    private static final Duration TTL = Duration.ofMinutes(5);

    @Override
    public String execute(UUID showId, UUID expenseId, UUID promoterId) {
        ExpenseLine line = registers.get(showId, promoterId).line(expenseId);
        if (line.fromContract()) return contracts.getSignedPdfUrl(expenseId, promoterId);
        ExpenseDocument document = owned.find(line, promoterId).getDocument();
        if (document == null) throw new ExpenseNotFoundException("Este gasto no tiene factura adjunta.");
        if (document.key() != null) return storage.signedDownloadUrl(document.key(), document.name(), TTL).url();
        return emailAttachments.downloadUrl(document.emailAttachmentId(), promoterId);
    }
}
