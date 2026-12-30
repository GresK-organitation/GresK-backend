package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** @param currency {@code null} para la del concierto */
public record IssueInvoiceCommand(UUID promoterId, UUID eventId, InvoiceParty recipient, String currency, List<Line> lines, LocalDate issueDate,
                                  LocalDate dueDate) {

    public record Line(String description, int quantity, BigDecimal unitPrice, BigDecimal taxRatePercentage) {

        public InvoiceLine toLine(String currency) {
            return new InvoiceLine(description, quantity, Money.of(unitPrice, currency), taxRatePercentage);
        }
    }
}
