package com.gresk.modules.finance.domain.model.valueobject;

/** El número de una factura: serie, año de expedición y posición, como en {@code INV-2026-007}. */
public record InvoiceNumber(InvoiceSeries series, int year, int sequence) {

    @Override
    public String toString() {
        return String.format("%s-%d-%03d", series.prefix(), year, sequence);
    }
}
