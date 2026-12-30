package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Lo que la promotora escribe de un gasto. Los importes van sin IVA; los tipos, en %.
 *
 * @param budgetPercentage lo previsto como % de la taquilla; {@code null} si hay un importe previsto
 * @param actualAmount     el de la factura; {@code null} si aún no ha llegado
 */
public record ExpenseDetails(CostSubcategory category, String beneficiary, String concept, BigDecimal budgetAmount, BigDecimal budgetPercentage,
                             BigDecimal actualAmount, BigDecimal vatRate, BigDecimal withholdingRate, LocalDate dueDate, String note,
                             String invoiceNumber, String iban) {

    /** Limpia y comprueba los datos. Si hay importe previsto, el porcentaje no cuenta. */
    public static ExpenseDetails of(CostSubcategory category, String beneficiary, String concept, BigDecimal budgetAmount, BigDecimal budgetPercentage,
                                    BigDecimal actualAmount, BigDecimal vatRate, BigDecimal withholdingRate, LocalDate dueDate, String note,
                                    String invoiceNumber, String iban) {
        if (category == null) throw new InvalidExpenseException("Elige el tipo de gasto.");
        String who = ExpenseFields.text(beneficiary, 255);
        if (who == null) throw new InvalidExpenseException("Indica a quién hay que pagar.");
        BigDecimal budget = ExpenseFields.amount(budgetAmount, "previsto");
        BigDecimal percentage = budget != null ? null : ExpenseFields.rate(budgetPercentage, "porcentaje de taquilla");
        BigDecimal actual = ExpenseFields.amount(actualAmount, "de la factura");
        if (budget == null && percentage == null && actual == null) {
            throw new InvalidExpenseException("Indica el importe previsto o el de la factura.");
        }
        return new ExpenseDetails(category, who, ExpenseFields.text(concept, 500), budget, percentage, actual, ExpenseFields.rate(vatRate, "IVA"),
                ExpenseFields.rate(withholdingRate, "retención"), dueDate, ExpenseFields.text(note, 500), ExpenseFields.text(invoiceNumber, 100),
                Iban.normalize(iban));
    }

    /** Un gasto del que solo se sabe cuánto se espera pagar. */
    public static ExpenseDetails planned(CostSubcategory category, String beneficiary, BigDecimal budget) {
        return of(category, beneficiary, null, budget, null, null, null, null, null, null, null, null);
    }

    /** El mismo número de factura del mismo beneficiario. */
    public boolean sameNumber(ExpenseDetails other) {
        return beneficiary.equalsIgnoreCase(other.beneficiary)
                && (invoiceNumber == null ? other.invoiceNumber == null : invoiceNumber.equalsIgnoreCase(other.invoiceNumber));
    }

    /** Lo que hay que volver a revisar si cambia. */
    public boolean sameInvoice(ExpenseDetails other) {
        return ExpenseFields.same(actualAmount, other.actualAmount) && ExpenseFields.same(vatRate, other.vatRate)
                && ExpenseFields.same(withholdingRate, other.withholdingRate);
    }

    public boolean sameMoney(ExpenseDetails other) {
        return sameInvoice(other) && ExpenseFields.same(budgetAmount, other.budgetAmount)
                && ExpenseFields.same(budgetPercentage, other.budgetPercentage);
    }
}
