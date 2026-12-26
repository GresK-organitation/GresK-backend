package com.gresk.modules.quotation.domain.model;

import com.gresk.modules.quotation.domain.exception.QuoteAlreadyConfirmedException;
import com.gresk.modules.quotation.domain.exception.QuoteCurrencyMismatchException;
import com.gresk.modules.quotation.domain.exception.QuoteLineNotFoundException;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Lo que va a costar montar un concierto, línea a línea del rider. Una por concierto y en una sola moneda. */
@Getter
public final class EventQuote {

    private final QuoteId id;
    private final EventId eventId;
    private final PromoterId promoterId;
    private final String currency;
    private QuoteStatus status;
    /** En el orden del rider. */
    private List<QuoteLine> lines;
    private final Instant createdAt;
    private Instant updatedAt;

    private EventQuote(QuoteId id, EventId eventId, PromoterId promoterId, String currency, QuoteStatus status, List<QuoteLine> lines,
                       Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.eventId = eventId;
        this.promoterId = promoterId;
        this.currency = currency;
        this.status = status;
        this.lines = List.copyOf(lines);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static EventQuote create(EventId eventId, PromoterId promoterId, String currency, List<QuoteLine> lines) {
        for (QuoteLine line : lines) requireCurrency(currency, line.assignment());
        Instant now = Instant.now();
        return new EventQuote(QuoteId.generate(), eventId, promoterId, currency, QuoteStatus.DRAFT, lines, now, now);
    }

    public static EventQuote reconstitute(QuoteId id, EventId eventId, PromoterId promoterId, String currency, QuoteStatus status, List<QuoteLine> lines,
                                          Instant createdAt, Instant updatedAt) {
        return new EventQuote(id, eventId, promoterId, currency, status, lines, createdAt, updatedAt);
    }

    /** Decide quién pone una línea y a cuánto; si ya la ponía alguien, lo sustituye. */
    public void assignSupplier(UUID lineId, SupplierAssignment assignment) {
        requireEditable();
        if (lines.stream().noneMatch(line -> line.id().equals(lineId))) throw new QuoteLineNotFoundException(lineId);
        requireCurrency(currency, assignment);
        lines = lines.stream().map(line -> line.id().equals(lineId) ? line.assignedTo(assignment) : line).toList();
        updatedAt = Instant.now();
    }

    public void confirm() {
        requireEditable();
        status = QuoteStatus.CONFIRMED;
        updatedAt = Instant.now();
    }

    /** La suma de los subtotales. Las líneas que aún no pone nadie cuentan cero. */
    public Money totalEstimatedCost() {
        return lines.stream().map(line -> line.subtotal(currency)).reduce(Money.zero(currency), Money::add);
    }

    /** Las líneas que todavía no pone nadie, mientras se pueden cambiar. */
    public List<QuoteLine> pendingLines() {
        return status == QuoteStatus.CONFIRMED ? List.of() : lines.stream().filter(line -> line.assignment() == null).toList();
    }

    private void requireEditable() {
        if (status == QuoteStatus.CONFIRMED) throw new QuoteAlreadyConfirmedException();
    }

    private static void requireCurrency(String currency, SupplierAssignment assignment) {
        if (assignment != null && !assignment.unitCost().currency().equals(currency)) {
            throw new QuoteCurrencyMismatchException(currency, assignment.unitCost().currency());
        }
    }
}
