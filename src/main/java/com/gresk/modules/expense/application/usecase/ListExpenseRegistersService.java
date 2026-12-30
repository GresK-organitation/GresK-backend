package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.ListExpenseRegistersUseCase;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ListExpenseRegistersService implements ListExpenseRegistersUseCase {

    private final ExpenseRegisters registers;

    @Override
    public List<ExpenseRegister> execute(UUID promoterId) {
        return registers.findAll(promoterId);
    }
}
