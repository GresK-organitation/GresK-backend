package com.gresk.modules.finance.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Cómo van los pagos de un contrato.
 *
 * @param settlement   la vigente; {@code null} si no se ha liquidado
 * @param installments sin los cancelados, por fecha de vencimiento
 */
public record ContractPaymentsView(Settlement settlement, List<Installment> installments) {

    public static final ContractPaymentsView NONE = new ContractPaymentsView(null, List.of());

    /**
     * @param status     el nombre de su estado, por ejemplo {@code DRAFT}
     * @param guaranteed {@code null} si el acuerdo no garantiza nada
     * @param percentage {@code null} si el acuerdo no lleva porcentaje
     */
    public record Settlement(UUID id, String status, String dealType, BigDecimal netBoxOffice, BigDecimal guaranteed, BigDecimal percentage,
                             BigDecimal payable) {}

    /**
     * @param purpose  el nombre de su motivo, por ejemplo {@code DEPOSIT}
     * @param status   {@code PENDING} o {@code PAID}
     * @param paidDate {@code null}, igual que {@code withheld}, mientras no se paga
     */
    public record Installment(UUID id, String purpose, String description, BigDecimal amount, LocalDate dueDate, String status,
                              LocalDate paidDate, BigDecimal withheld) {}
}
