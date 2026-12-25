package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvoiceDateOutOfOrderException;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.LocalDate;

/** Por dónde va una serie de facturas de una promotora en un año. Los números salen seguidos, sin huecos y en orden de fecha. */
@Getter
public final class InvoiceCounter {

    private final PromoterId promoterId;
    private final InvoiceSeries series;
    private final int year;
    private int lastNumber;
    /** {@code null} si aún no hay ninguna. */
    private LocalDate lastIssueDate;

    public InvoiceCounter(PromoterId promoterId, InvoiceSeries series, int year, int lastNumber, LocalDate lastIssueDate) {
        this.promoterId = promoterId;
        this.series = series;
        this.year = year;
        this.lastNumber = lastNumber;
        this.lastIssueDate = lastIssueDate;
    }

    /** @throws InvoiceDateOutOfOrderException si la serie ya tiene una factura con fecha posterior */
    public InvoiceNumber next(LocalDate issueDate) {
        if (lastIssueDate != null && issueDate.isBefore(lastIssueDate)) throw new InvoiceDateOutOfOrderException(lastIssueDate);
        lastNumber++;
        lastIssueDate = issueDate;
        return new InvoiceNumber(series, year, lastNumber);
    }
}
