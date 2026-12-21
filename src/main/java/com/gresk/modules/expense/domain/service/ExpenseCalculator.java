package com.gresk.modules.expense.domain.service;

import com.gresk.modules.expense.domain.model.ContractFee;
import com.gresk.modules.expense.domain.model.ExpenseRecord;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.ExpenseView;
import com.gresk.modules.expense.domain.model.ExpenseView.NextPayment;
import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Convierte lo guardado en lo que se enseña: impuestos, lo pagado, lo pendiente y el estado. */
public final class ExpenseCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private ExpenseCalculator() {}

    public static ExpenseView manual(ExpenseRecord r, BigDecimal grossBoxOffice, String rememberedIban, LocalDate today) {
        BigDecimal budget = r.budgetAmount();
        if (budget == null && r.budgetPercentage() != null) budget = percent(grossBoxOffice, r.budgetPercentage());

        BigDecimal vat = percent(r.actualAmount(), r.vatRate());
        BigDecimal withheld = percent(r.actualAmount(), r.withholdingRate());
        BigDecimal total = r.actualAmount() == null ? BigDecimal.ZERO : r.actualAmount().add(vat).subtract(withheld);
        boolean paid = r.status() == ExpenseStatus.PAID;
        BigDecimal pending = paid ? BigDecimal.ZERO : total;

        return new ExpenseView(r.id(), r.showId(), false, r.category(), r.beneficiary(), r.concept(),
                budget, r.budgetPercentage(), r.actualAmount(), r.vatRate(), vat, r.withholdingRate(), withheld,
                total, paid ? total : BigDecimal.ZERO, pending,
                pending.signum() > 0 ? new NextPayment(pending, "Importe completo", null) : null,
                r.dueDate(), !paid && r.dueDate() != null && r.dueDate().isBefore(today),
                r.status(), r.note(), r.invoiceNumber(), r.iban() != null ? r.iban() : rememberedIban,
                r.documentName(), r.paidDate(), r.paymentMethod(), null);
    }

    /** @param extra IVA, retención e IBAN añadidos por la promotora; null si no ha tocado nada. */
    public static ExpenseView artist(ContractFee c, ExpenseRecord extra, String rememberedIban, LocalDate today) {
        BigDecimal vatRate = extra != null ? extra.vatRate() : null;
        BigDecimal whtRate = withholdingRate(c, extra);

        ContractFee.Settlement st = c.settlement();
        BigDecimal actual = !c.signed() ? null : st != null ? st.payable() : c.fee();
        BigDecimal remaining = remaining(c);

        List<ContractFee.Installment> paidOnes = c.installments().stream().filter(i -> "PAID".equals(i.status())).toList();
        BigDecimal paid = BigDecimal.ZERO;
        for (var i : paidOnes) {
            BigDecimal withheld = i.withheld() != null ? i.withheld() : BigDecimal.ZERO;
            paid = paid.add(i.amount()).add(percent(i.amount(), vatRate)).subtract(withheld);
        }
        if (st != null && "PAID".equals(st.status())) {
            // Liquidación cerrada: lo que no consta como plazo también se pagó.
            BigDecimal recorded = paidOnes.stream().map(ContractFee.Installment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
            paid = paid.add(withTaxes(st.payable().subtract(recorded).max(BigDecimal.ZERO), vatRate, whtRate));
        }
        BigDecimal pending = withTaxes(remaining, vatRate, whtRate);

        ContractFee.Installment next = nextInstallment(c);
        NextPayment nextPayment = null;
        if (remaining.signum() > 0) {
            BigDecimal base = next != null ? next.amount().min(remaining) : remaining;
            nextPayment = new NextPayment(withTaxes(base, vatRate, whtRate), next != null ? label(next) : "Resto del caché",
                    next != null ? next.id() : null);
        }

        ExpenseStatus status = !c.signed() ? ExpenseStatus.MISSING
                : st != null && "DRAFT".equals(st.status()) ? ExpenseStatus.REVIEW
                : remaining.signum() > 0 ? ExpenseStatus.APPROVED : ExpenseStatus.PAID;

        LocalDate due = next != null ? next.dueDate() : null;
        LocalDate lastPaid = paidOnes.stream().map(ContractFee.Installment::paidDate)
                .filter(java.util.Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);

        return new ExpenseView(c.contractId(), c.showId(), true, CostSubcategory.ARTIST_FEE,
                c.artistName() != null ? c.artistName() : "Artista sin nombre", "Caché · " + c.reference(),
                c.fee(), null, actual, vatRate, percent(actual, vatRate), whtRate, percent(actual, whtRate),
                paid.add(pending), paid, pending, nextPayment, due,
                status != ExpenseStatus.PAID && due != null && due.isBefore(today),
                status, extra != null ? extra.note() : null, null,
                extra != null && extra.iban() != null ? extra.iban() : rememberedIban,
                c.signedPdf() ? c.reference() + "-firmado.pdf" : null, lastPaid, null, c);
    }

    /** Caché que falta por pagar, sin impuestos y con los anticipos ya restados. */
    public static BigDecimal remaining(ContractFee c) {
        if (!c.signed()) return BigDecimal.ZERO;
        if (c.settlement() != null && "PAID".equals(c.settlement().status())) return BigDecimal.ZERO;
        BigDecimal due = c.settlement() != null ? c.settlement().payable() : c.fee();
        BigDecimal paid = c.installments().stream().filter(i -> "PAID".equals(i.status()))
                .map(ContractFee.Installment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return due.subtract(paid).max(BigDecimal.ZERO);
    }

    public static ContractFee.Installment nextInstallment(ContractFee c) {
        return c.installments().stream().filter(i -> "PENDING".equals(i.status()))
                .min(Comparator.comparing(ContractFee.Installment::dueDate)).orElse(null);
    }

    /** La del gasto manda; si no, la del contrato; si el contrato solo dice el tipo, la habitual (IRPF 15 %, IRNR 24 %). */
    public static BigDecimal withholdingRate(ContractFee c, ExpenseRecord extra) {
        if (extra != null && extra.withholdingRate() != null) return extra.withholdingRate();
        if (c.withholdingType() == null || "NONE".equals(c.withholdingType())) return null;
        if (c.withholdingRate() != null) return c.withholdingRate();
        return switch (c.withholdingType()) {
            case "IRPF_DOMESTIC" -> BigDecimal.valueOf(15);
            case "IRNR_NON_RESIDENT" -> BigDecimal.valueOf(24);
            default -> null;
        };
    }

    private static String label(ContractFee.Installment i) {
        if (i.description() != null && !i.description().isBlank()) return i.description();
        return "DEPOSIT".equals(i.purpose()) ? "Anticipo" : "Saldo";
    }

    private static BigDecimal withTaxes(BigDecimal base, BigDecimal vatRate, BigDecimal whtRate) {
        return base.add(percent(base, vatRate)).subtract(percent(base, whtRate));
    }

    public static BigDecimal percent(BigDecimal base, BigDecimal rate) {
        if (base == null || rate == null) return BigDecimal.ZERO;
        return base.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
