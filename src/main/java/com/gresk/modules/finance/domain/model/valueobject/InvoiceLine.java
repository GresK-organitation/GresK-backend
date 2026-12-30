package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.domain.exception.InvalidInvoiceException;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.List;

/**
 * Una línea de factura. En una rectificativa la cantidad es negativa, y con ella los importes.
 *
 * @param unitPrice         sin IVA
 * @param taxRatePercentage el tipo de IVA, de 0 a 100
 */
public record InvoiceLine(String description, int quantity, Money unitPrice, BigDecimal taxRatePercentage) {

    public InvoiceLine {
        if (description == null || description.isBlank()) throw new InvalidInvoiceException("Cada línea necesita una descripción.");
        if (quantity == 0) throw new InvalidInvoiceException("La cantidad no puede ser cero.");
        if (unitPrice == null) throw new InvalidInvoiceException("Cada línea necesita un precio.");
        if (!Percentages.isValid(taxRatePercentage)) throw new InvalidInvoiceException("El IVA tiene que estar entre 0 y 100.");
    }

    /** La base imponible. */
    public BigDecimal subtotal() {
        return Money.round(unitPrice.amount().multiply(BigDecimal.valueOf(quantity)));
    }

    /** El IVA, redondeado línea a línea: la suma de las líneas es siempre el IVA de la factura. */
    public BigDecimal tax() {
        return Money.round(subtotal().multiply(taxRatePercentage).movePointLeft(2));
    }

    public BigDecimal total() {
        return subtotal().add(tax());
    }

    /** La misma línea, en negativo. */
    InvoiceLine reversed() {
        return new InvoiceLine(description, -quantity, unitPrice, taxRatePercentage);
    }

    public static List<InvoiceLine> reversed(List<InvoiceLine> lines) {
        return lines.stream().map(InvoiceLine::reversed).toList();
    }
}
