package com.gresk.modules.quotation.infrastructure.web.mapper;

import com.gresk.modules.quotation.application.dto.SupplierSuggestion;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.model.SupplierUsageLine;
import com.gresk.modules.quotation.domain.model.SupplierUsageSummary;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.modules.quotation.infrastructure.web.dto.EventQuoteResponse;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierSuggestionResponse;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierUsageLineResponse;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierUsageSummaryResponse;
import com.gresk.modules.supplier.api.SupplierOfferView;
import org.springframework.stereotype.Component;

@Component
public class QuotationWebMapper {

    public EventQuoteResponse toResponse(EventQuote quote) {
        return new EventQuoteResponse(quote.getId().value(), quote.getEventId().value(), quote.getPromoterId().value(), quote.getCurrency(),
                quote.getStatus(), quote.getLines().stream().map(line -> toResponse(line, quote.getCurrency())).toList(),
                quote.totalEstimatedCost().amount(), quote.getCreatedAt(), quote.getUpdatedAt());
    }

    public SupplierSuggestionResponse toResponse(SupplierSuggestion suggestion) {
        SupplierOfferView offer = suggestion.offer();
        return new SupplierSuggestionResponse(suggestion.lineId(), offer.supplierId(), offer.supplierName(), offer.catalogItemId(), offer.itemName(),
                offer.unitPrice().amount(), offer.unitPrice().currency());
    }

    public SupplierUsageSummaryResponse toResponse(SupplierUsageSummary summary) {
        return new SupplierUsageSummaryResponse(summary.supplierId(), summary.eventsCount(),
                summary.totals().stream().map(total -> new SupplierUsageSummaryResponse.Total(total.amount(), total.currency())).toList(),
                summary.lastUsedAt(), summary.lastEventTitle());
    }

    public SupplierUsageLineResponse toResponse(SupplierUsageLine line) {
        return new SupplierUsageLineResponse(line.eventId(), line.eventTitle(), line.eventDate(), line.description(), line.quantity(),
                line.unitCost().amount(), line.unitCost().currency(), line.subtotal().amount());
    }

    private static EventQuoteResponse.Line toResponse(QuoteLine line, String currency) {
        SupplierAssignment assignment = line.assignment();
        boolean assigned = assignment != null;
        return new EventQuoteResponse.Line(line.id(), line.source().riderType(), line.source().riderId(), line.source().lineItemId(), line.category(),
                line.description(), line.quantity(), line.fulfillmentSource(),
                assigned && assignment.supplierId() != null ? assignment.supplierId().value() : null, assigned ? assignment.catalogItemId() : null,
                assigned ? assignment.unitCost().amount() : null, assigned ? assignment.unitCost().currency() : null, line.subtotal(currency).amount());
    }
}
