package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.GetExpenseRegisterUseCase;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetExpenseRegisterService implements GetExpenseRegisterUseCase {

    private final ExpenseRegisters registers;

    @Override
    public ExpenseRegister execute(UUID showId, UUID promoterId) {
        return registers.get(showId, promoterId);
    }
}
