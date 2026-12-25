package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.ExpenseStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Todos los gastos de una producción con sus totales. Los cachés de los artistas, primero. */
public record ExpenseRegister(Production production, ExpenseTotals totals, List<ExpenseLine> lines) {

    /** @param expenseId el gasto que hay que resolver; {@code null} si el problema no es de un gasto */
    public record Blocker(String message, UUID expenseId) {}

    public static ExpenseRegister of(Production production, List<ExpenseLine> lines) {
        return new ExpenseRegister(production, ExpenseTotals.of(lines), lines);
    }

    /** @throws ExpenseNotFoundException si no es un gasto de esta producción */
    public ExpenseLine line(UUID id) {
        return lines.stream().filter(line -> line.id().equals(id)).findFirst()
                .orElseThrow(() -> new ExpenseNotFoundException("No encontramos ese gasto."));
    }

    public List<ExpenseLine> unpaidLines() {
        return lines.stream().filter(line -> line.status() != ExpenseStatus.PAID).toList();
    }

    public void requireOpen() {
        if (production.isClosed()) {
            throw new ExpenseRuleException("La producción ya está cerrada: solo puedes pagar lo que queda pendiente.");
        }
    }

    /** Lo que impide cerrarla. Puede quedar algo por pagar, pero no facturas sin llegar ni sin revisar. */
    public List<Blocker> closingBlockers() {
        if (production.isClosed()) return List.of();
        Stream<Blocker> notFinished = production.isFinished() ? Stream.empty()
                : Stream.of(new Blocker("Podrás cerrar la producción cuando el concierto haya terminado.", null));
        return Stream.concat(notFinished, lines.stream().flatMap(line -> blocker(line).stream())).toList();
    }

    public void requireClosable() {
        if (production.isClosed()) throw new ExpenseRuleException("Esta producción ya está cerrada.");
        List<Blocker> blockers = closingBlockers();
        if (!blockers.isEmpty()) {
            throw new ExpenseRuleException(blockers.stream().map(Blocker::message).collect(Collectors.joining(". ")));
        }
    }

    private static Optional<Blocker> blocker(ExpenseLine line) {
        String problem = switch (line.status()) {
            case MISSING -> line.fromContract() ? "Falta firmar el contrato de " : "Falta la factura de ";
            case REVIEW -> line.fromContract() ? "Falta aprobar la liquidación de " : "Falta revisar la factura de ";
            case APPROVED, PAID -> null;
        };
        return problem == null ? Optional.empty() : Optional.of(new Blocker(problem + line.beneficiary(), line.id()));
    }
}
