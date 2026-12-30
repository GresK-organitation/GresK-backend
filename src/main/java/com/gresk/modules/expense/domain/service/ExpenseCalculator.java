package com.gresk.modules.expense.domain.service;

import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine.NextPayment;
import com.gresk.modules.expense.domain.model.valueobject.Production;
import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

/** Convierte lo guardado en lo que se enseña: impuestos, lo pagado, lo pendiente y el estado. */
public final class ExpenseCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private ExpenseCalculator() {}

    /** @param rememberedIban el último que se usó con ese proveedor, por si el gasto no tiene; {@code null} si no hay */
    public static ExpenseLine line(Expense expense, Production production, String rememberedIban, LocalDate today) {
        ExpenseDetails details = expense.getDetails();
        BigDecimal budget = details.budgetAmount();
        if (budget == null && details.budgetPercentage() != null) budget = percent(production.boxOfficeFor(details.category()), details.budgetPercentage());

        BigDecimal actual = details.actualAmount();
        BigDecimal vat = percent(actual, details.vatRate());
        BigDecimal withheld = percent(actual, details.withholdingRate());
        BigDecimal total = actual == null ? BigDecimal.ZERO : actual.add(vat).subtract(withheld);
        boolean paid = expense.getStatus() == ExpenseStatus.PAID;
        BigDecimal pending = paid ? BigDecimal.ZERO : total;

        return new ExpenseLine(expense.getId().value(), expense.getShowId(), details.category(), details.beneficiary(), details.concept(), budget,
                details.budgetPercentage(), actual, details.vatRate(), vat, details.withholdingRate(), withheld, total, paid ? total : BigDecimal.ZERO,
                pending, pending.signum() > 0 ? new NextPayment(pending, "Importe completo", null) : null, details.dueDate(),
                !paid && isBefore(details.dueDate(), today), expense.getStatus(), details.note(), details.invoiceNumber(),
                details.iban() != null ? details.iban() : rememberedIban, expense.getDocument() == null ? null : expense.getDocument().name(),
                expense.getPaidDate(), expense.getPaymentMethod(), null);
    }

    /** @param extras {@code null} si la promotora no ha completado nada */
    public static ExpenseLine line(ArtistFee fee, ArtistFeeExtras extras, String rememberedIban, LocalDate today) {
        BigDecimal vatRate = extras != null ? extras.vatRate() : null;
        BigDecimal withholdingRate = extras != null && extras.withholdingRate() != null ? extras.withholdingRate() : fee.defaultWithholdingRate();
        BigDecimal actual = fee.signed() ? fee.payable() : null;
        BigDecimal paid = paid(fee, vatRate, withholdingRate);
        BigDecimal pending = withTaxes(fee.remaining(), vatRate, withholdingRate);
        ExpenseStatus status = fee.status();
        LocalDate due = fee.nextInstallment().map(ArtistFee.Installment::dueDate).orElse(null);
        LocalDate lastPaid = fee.paidInstallments().stream().map(ArtistFee.Installment::paidDate).filter(Objects::nonNull)
                .max(Comparator.naturalOrder()).orElse(null);

        return new ExpenseLine(fee.contractId(), fee.showId(), CostSubcategory.ARTIST_FEE,
                fee.artistName() != null ? fee.artistName() : "Artista sin nombre", "Caché · " + fee.reference(), fee.fee(), null, actual, vatRate,
                percent(actual, vatRate), withholdingRate, percent(actual, withholdingRate), paid.add(pending), paid, pending,
                nextPayment(fee, vatRate, withholdingRate), due, status != ExpenseStatus.PAID && isBefore(due, today), status,
                extras != null ? extras.note() : null, null, extras != null && extras.iban() != null ? extras.iban() : rememberedIban,
                fee.signedPdf() ? fee.reference() + "-firmado.pdf" : null, lastPaid, null, fee);
    }

    private static BigDecimal paid(ArtistFee fee, BigDecimal vatRate, BigDecimal withholdingRate) {
        BigDecimal paid = fee.paidInstallments().stream().map(installment -> installment.amount().add(percent(installment.amount(), vatRate))
                .subtract(installment.withheld() != null ? installment.withheld() : BigDecimal.ZERO)).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!fee.isSettledAndPaid()) return paid;
        // Con la liquidación pagada, lo que no consta como plazo también se pagó.
        BigDecimal unrecorded = fee.payable().subtract(fee.paidInInstallments()).max(BigDecimal.ZERO);
        return paid.add(withTaxes(unrecorded, vatRate, withholdingRate));
    }

    private static NextPayment nextPayment(ArtistFee fee, BigDecimal vatRate, BigDecimal withholdingRate) {
        BigDecimal remaining = fee.remaining();
        if (remaining.signum() <= 0) return null;
        return fee.nextInstallment()
                .map(next -> new NextPayment(withTaxes(next.amount().min(remaining), vatRate, withholdingRate), next.label(), next.id()))
                .orElseGet(() -> new NextPayment(withTaxes(remaining, vatRate, withholdingRate), "Resto del caché", null));
    }

    private static boolean isBefore(LocalDate date, LocalDate today) {
        return date != null && date.isBefore(today);
    }

    private static BigDecimal withTaxes(BigDecimal base, BigDecimal vatRate, BigDecimal withholdingRate) {
        return base.add(percent(base, vatRate)).subtract(percent(base, withholdingRate));
    }

    private static BigDecimal percent(BigDecimal base, BigDecimal rate) {
        if (base == null || rate == null) return BigDecimal.ZERO;
        return base.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
