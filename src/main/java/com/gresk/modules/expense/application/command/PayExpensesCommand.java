package com.gresk.modules.expense.application.command;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * @param paidDate {@code null} para hoy
 * @param method   {@code null} para transferencia
 */
public record PayExpensesCommand(List<UUID> expenseIds, LocalDate paidDate, String method) {}
