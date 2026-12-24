package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** La parte de los ficheros que toca la base de datos: el almacén se usa siempre fuera de su transacción. */
@Slf4j
@Component
@RequiredArgsConstructor
class ExpenseDocuments {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ExpenseRepository expenses;
    private final FileStoragePort storage;

    /** @return dónde está el fichero anterior, que ya sobra; {@code null} si no había */
    @Transactional
    public String attach(UUID showId, UUID expenseId, UUID promoterId, ExpenseDocument document) {
        Expense expense = owned.find(registers.lock(showId, promoterId).line(expenseId), promoterId);
        String replaced = expense.getUploadedKey();
        expense.attach(document);
        expenses.save(expense);
        return replaced;
    }

    /** @return dónde está su fichero, que ya sobra; {@code null} si no tenía */
    @Transactional
    public String deleteExpense(UUID showId, UUID expenseId, UUID promoterId) {
        ExpenseRegister register = registers.lock(showId, promoterId);
        register.requireOpen();
        ExpenseLine line = register.line(expenseId);
        if (line.fromContract()) throw new ExpenseRuleException("Este gasto viene de un contrato. Para quitarlo, cancela el contrato.");
        Expense expense = owned.find(line, promoterId);
        expense.requireDeletable();
        expenses.delete(expense);
        return expense.getUploadedKey();
    }

    /** Que quede un fichero suelto es preferible a decir que ha fallado algo que ya está guardado. */
    void discard(String key) {
        if (key == null) return;
        try {
            storage.delete(key);
        } catch (RuntimeException e) {
            log.warn("No se ha podido borrar la factura {}", key, e);
        }
    }
}
