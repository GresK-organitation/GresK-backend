package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventView;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class FinanceFixtures {

    private FinanceFixtures() {}

    /** Un concierto que ya ha pasado. */
    static EventView event(UUID id, UUID promoter, String price, String currency) {
        return event(id, promoter, price, currency, Instant.EPOCH);
    }

    static EventView event(UUID id, UUID promoter, String price, String currency, Instant date) {
        return new EventView(id, promoter, "Bolo", null, EventView.Status.PUBLISHED, date, Set.of(), new BigDecimal(price), currency, new BigDecimal("10.00"), 100, 0, null, null,
                List.of(), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0));
    }

    static EventView cancelled(EventView event) {
        return new EventView(event.id(), event.promoterId(), event.title(), null, EventView.Status.CANCELLED, event.date(), Set.of(), event.price(),
                event.currency(), event.ticketVatRate(), 100, 0, null, null, List.of(), event.ratings());
    }
}
