package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.email.api.AttachmentScreeningApi;
import com.gresk.modules.expense.application.port.in.AttachExpenseDocumentUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class AttachExpenseDocumentService implements AttachExpenseDocumentUseCase {

    private final ExpenseRegisters registers;
    private final ExpenseDocuments documents;
    private final AttachmentScreeningApi screening;
    private final FileStoragePort storage;

    private static final int MAX_NAME_LENGTH = 300;

    @Override
    public void execute(UUID showId, UUID expenseId, UUID promoterId, FileUpload file) {
        if (registers.get(showId, promoterId).line(expenseId).fromContract()) {
            throw new ExpenseRuleException("El documento de este gasto es su contrato firmado.");
        }
        String name = cleanName(file.filename());
        screening.findProblem(name, file.content()).ifPresent(problem -> {
            throw new InvalidExpenseException(problem);
        });
        String key = "expenses/" + promoterId + "/" + expenseId + "/" + UUID.randomUUID();
        storage.put(key, file.content(), file.contentType() != null ? file.contentType() : "application/octet-stream");
        documents.discard(attach(showId, expenseId, promoterId, ExpenseDocument.uploaded(key, name)));
    }

    private String attach(UUID showId, UUID expenseId, UUID promoterId, ExpenseDocument document) {
        try {
            return documents.attach(showId, expenseId, promoterId, document);
        } catch (RuntimeException e) {
            documents.discard(document.key()); // sin gasto que lo tenga, sobra
            throw e;
        }
    }

    /** Sin la ruta que mandan algunos navegadores. Si es muy largo se queda el final, que tiene la extensión. */
    private static String cleanName(String filename) {
        if (filename == null || filename.isBlank()) return "factura";
        String name = filename.replaceAll(".*[/\\\\]", "");
        return name.length() > MAX_NAME_LENGTH ? name.substring(name.length() - MAX_NAME_LENGTH) : name;
    }
}
