package com.gresk.modules.expense.application;

import com.gresk.modules.expense.domain.model.ExpenseView;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort.Production;

import java.util.List;

/** Todos los gastos de una producción con sus totales. */
public record ExpenseRegister(Production production, ExpenseView.Totals totals, List<ExpenseView> expenses) {}
