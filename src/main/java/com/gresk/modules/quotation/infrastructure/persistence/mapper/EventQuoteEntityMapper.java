package com.gresk.modules.quotation.infrastructure.persistence.mapper;

import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteId;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.model.valueobject.RiderItemReference;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.modules.quotation.infrastructure.persistence.entity.EventQuoteEntity;
import com.gresk.modules.quotation.infrastructure.persistence.entity.QuoteLineEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EventQuoteEntityMapper {

    public EventQuote toDomain(EventQuoteEntity entity) {
        return EventQuote.reconstitute(new QuoteId(entity.getId()), new EventId(entity.getEventId()), PromoterId.of(entity.getPromoterId()),
                entity.getCurrency(), entity.getStatus(), entity.getLines().stream().map(this::toDomain).toList(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public EventQuoteEntity toEntity(EventQuote quote) {
        EventQuoteEntity entity = EventQuoteEntity.builder()
                .id(quote.getId().value()).eventId(quote.getEventId().value()).promoterId(quote.getPromoterId().value())
                .currency(quote.getCurrency()).status(quote.getStatus()).createdAt(quote.getCreatedAt()).updatedAt(quote.getUpdatedAt())
                .build();
        List<QuoteLine> lines = quote.getLines();
        for (int position = 0; position < lines.size(); position++) {
            entity.getLines().add(toEntity(lines.get(position), position, entity));
        }
        return entity;
    }

    private QuoteLine toDomain(QuoteLineEntity entity) {
        SupplierAssignment assignment = entity.getUnitCostAmount() == null ? null : new SupplierAssignment(
                entity.getSupplierId() == null ? null : SupplierId.of(entity.getSupplierId()), entity.getCatalogItemId(),
                Money.of(entity.getUnitCostAmount(), entity.getUnitCostCurrency()));
        return new QuoteLine(entity.getId(), new RiderItemReference(entity.getRiderType(), entity.getRiderId(), entity.getLineItemId()),
                entity.getCategory(), entity.getDescription(), entity.getQuantity(), entity.getFulfillmentSource(), assignment);
    }

    private QuoteLineEntity toEntity(QuoteLine line, int position, EventQuoteEntity quote) {
        QuoteLineEntity.QuoteLineEntityBuilder entity = QuoteLineEntity.builder()
                .id(line.id()).quote(quote).riderType(line.source().riderType()).riderId(line.source().riderId())
                .lineItemId(line.source().lineItemId()).category(line.category()).description(line.description()).quantity(line.quantity())
                .fulfillmentSource(line.fulfillmentSource()).position(position);
        SupplierAssignment assignment = line.assignment();
        if (assignment != null) {
            entity.supplierId(assignment.supplierId() == null ? null : assignment.supplierId().value()).catalogItemId(assignment.catalogItemId())
                    .unitCostAmount(assignment.unitCost().amount()).unitCostCurrency(assignment.unitCost().currency());
        }
        return entity.build();
    }
}
