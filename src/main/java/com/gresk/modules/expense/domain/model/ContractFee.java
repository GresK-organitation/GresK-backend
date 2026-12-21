package com.gresk.modules.expense.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Caché de un artista tal como está en su contrato, su liquidación vigente y sus plazos de pago. */
public record ContractFee(
        UUID contractId, UUID showId, String reference, String contractStatus, String artistName,
        BigDecimal fee, String withholdingType, BigDecimal withholdingRate, boolean signedPdf,
        Settlement settlement, List<Installment> installments) {

    public boolean signed() {
        return "SIGNED".equals(contractStatus) || "ARCHIVED".equals(contractStatus);
    }

    public record Settlement(UUID id, String status, String dealType, BigDecimal netBoxOffice,
                             BigDecimal guaranteed, BigDecimal percentageComponent, BigDecimal payable) {}

    public record Installment(UUID id, String purpose, String description, BigDecimal amount, LocalDate dueDate,
                              String status, LocalDate paidDate, BigDecimal withheld) {}
}
