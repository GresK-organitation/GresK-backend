package com.gresk.modules.expense.application;

import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.ExpenseView;
import com.gresk.modules.show.application.command.SettleShowCommand;
import com.gresk.modules.show.application.port.in.SettleShowUseCase;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Cierre de una producción. Los costes los calcula el registro de gastos; la promotora solo confirma
 * asistencia e ingresos. Puede quedar algo por pagar, pero no facturas sin llegar ni sin revisar.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CloseProductionUseCase {

    private final ExpenseRepositoryPort repository;
    private final ExpenseQueryService   query;
    private final SettleShowUseCase     settleShow;

    /** @param expenseId gasto que hay que resolver, o null si el problema no es de un gasto. */
    public record Blocker(String message, UUID expenseId) {}

    public static List<Blocker> blockers(ExpenseRegister register) {
        List<Blocker> blockers = new ArrayList<>();
        if (register.production().closing() != null) return blockers;
        if (!"FINALIZADO".equals(register.production().status())) {
            blockers.add(new Blocker("Podrás cerrar la producción cuando el concierto haya terminado.", null));
        }
        for (ExpenseView e : register.expenses()) {
            if (e.status() == ExpenseStatus.MISSING) {
                blockers.add(new Blocker((e.fromContract() ? "Falta firmar el contrato de " : "Falta la factura de ")
                        + e.beneficiary(), e.id()));
            } else if (e.status() == ExpenseStatus.REVIEW) {
                blockers.add(new Blocker((e.fromContract() ? "Falta aprobar la liquidación de " : "Falta revisar la factura de ")
                        + e.beneficiary(), e.id()));
            }
        }
        return blockers;
    }

    public void close(UUID showId, UUID promoterId, int attendance, BigDecimal revenue) {
        if (attendance < 0) throw new ValidationException("INVALID_CLOSING", "La asistencia no puede ser negativa.");
        if (revenue == null || revenue.signum() < 0) throw new ValidationException("INVALID_CLOSING", "Indica los ingresos.");

        repository.lockProduction(showId, promoterId);
        ExpenseRegister register = query.register(showId, promoterId);
        if (register.production().closing() != null) throw new ExpenseRuleException("Esta producción ya está cerrada.");
        List<Blocker> blockers = blockers(register);
        if (!blockers.isEmpty()) {
            throw new ExpenseRuleException(String.join(". ", blockers.stream().map(Blocker::message).toList()));
        }
        settleShow.execute(new SettleShowCommand(showId.toString(), promoterId.toString(), attendance, revenue,
                register.totals().actual()));
    }
}
