package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.CloseProductionUseCase;
import com.gresk.modules.expense.domain.exception.InvalidClosingException;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class CloseProductionService implements CloseProductionUseCase {

    private final ExpenseRegisters registers;
    private final ShowApi shows;

    @Override
    public void execute(UUID showId, UUID promoterId, int attendance, BigDecimal revenue) {
        if (attendance < 0) throw new InvalidClosingException("La asistencia no puede ser negativa.");
        if (revenue == null || revenue.signum() < 0) throw new InvalidClosingException("Indica los ingresos.");
        ExpenseRegister register = registers.lock(showId, promoterId);
        register.requireClosable();
        shows.settle(showId, promoterId, attendance, revenue, register.totals().actual());
    }
}
