package com.gresk.modules.finance.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Un plazo de pago de un contrato.
 *
 * @param purpose el nombre de su motivo, por ejemplo {@code DEPOSIT}
 * @param status  el nombre de su estado, por ejemplo {@code PENDING}
 */
public record InstallmentView(UUID id, UUID contractId, String purpose, BigDecimal amount, String currency, LocalDate dueDate, String status) {}
