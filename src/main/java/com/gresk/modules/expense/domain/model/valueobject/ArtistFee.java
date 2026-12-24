package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.finance.api.WithholdingKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * El caché de un artista tal como está en su contrato, su liquidación vigente y sus plazos de pago.
 *
 * @param signed     también si el contrato ya está archivado
 * @param settlement {@code null} si aún no se ha liquidado
 */
public record ArtistFee(UUID contractId, UUID showId, String reference, String contractStatus, boolean signed, String artistName, BigDecimal fee,
                        String withholdingType, BigDecimal withholdingRate, boolean signedPdf, Settlement settlement, List<Installment> installments) {

    public record Settlement(UUID id, String status, String dealType, BigDecimal netBoxOffice, BigDecimal guaranteed, BigDecimal percentageComponent,
                             BigDecimal payable) {

        boolean isPaid() {
            return "PAID".equals(status);
        }

        boolean isDraft() {
            return "DRAFT".equals(status);
        }
    }

    public record Installment(UUID id, String purpose, String description, BigDecimal amount, LocalDate dueDate, String status, LocalDate paidDate,
                              BigDecimal withheld) {

        public boolean isPaid() {
            return "PAID".equals(status);
        }

        public String label() {
            if (description != null && !description.isBlank()) return description;
            return "DEPOSIT".equals(purpose) ? "Anticipo" : "Saldo";
        }
    }

    /** Lo que se le debe en total, sin impuestos: lo liquidado o, si no se ha liquidado, lo pactado. */
    public BigDecimal payable() {
        return settlement != null ? settlement.payable() : fee;
    }

    /** Lo que falta por pagar, sin impuestos y con los anticipos ya restados. */
    public BigDecimal remaining() {
        if (!signed || isSettledAndPaid()) return BigDecimal.ZERO;
        return payable().subtract(paidInInstallments()).max(BigDecimal.ZERO);
    }

    public BigDecimal paidInInstallments() {
        return paidInstallments().stream().map(Installment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Installment> paidInstallments() {
        return installments.stream().filter(Installment::isPaid).toList();
    }

    /** El siguiente plazo por pagar. */
    public Optional<Installment> nextInstallment() {
        return installments.stream().filter(installment -> "PENDING".equals(installment.status())).min(Comparator.comparing(Installment::dueDate));
    }

    public boolean isSettledAndPaid() {
        return settlement != null && settlement.isPaid();
    }

    public ExpenseStatus status() {
        if (!signed) return ExpenseStatus.MISSING;
        if (settlement != null && settlement.isDraft()) return ExpenseStatus.REVIEW;
        return remaining().signum() > 0 ? ExpenseStatus.APPROVED : ExpenseStatus.PAID;
    }

    /** La del contrato; si solo dice el tipo, la habitual (IRPF 15 %, IRNR 24 %). {@code null} si no lleva. */
    public BigDecimal defaultWithholdingRate() {
        if (withholdingType == null || "NONE".equals(withholdingType)) return null;
        if (withholdingRate != null) return withholdingRate;
        return switch (withholdingType) {
            case "IRPF_DOMESTIC" -> BigDecimal.valueOf(15);
            case "IRNR_NON_RESIDENT" -> BigDecimal.valueOf(24);
            default -> null;
        };
    }

    public WithholdingKind withholdingKind(BigDecimal rate) {
        if (rate == null || rate.signum() == 0) return WithholdingKind.NONE;
        return "IRNR_NON_RESIDENT".equals(withholdingType) ? WithholdingKind.IRNR_NON_RESIDENT : WithholdingKind.IRPF_DOMESTIC;
    }
}
