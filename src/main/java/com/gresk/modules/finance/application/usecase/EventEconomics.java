package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.ProductionCostProvider;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** La taquilla y los costes de un concierto, juntando lo que saben los módulos de entradas y de gastos con el presupuesto. */
@Component
@RequiredArgsConstructor
class EventEconomics {

    private final TicketApi tickets;
    private final ProductionCostProvider expenses;
    private final EventFinancialPlanRepository plans;

    BoxOffice boxOffice(EventView event) {
        TicketSalesView sales = tickets.getSales(List.of(event.id())).getOrDefault(event.id(), TicketSalesView.NONE);
        return new BoxOffice(Money.of(sales.gross(event.price()), Currencies.orDefault(event.currency())), event.ticketVatRate(), sales.sold());
    }

    /** Los gastos apuntados en su producción o, si no hay ninguno, los de su presupuesto. Vacío si tampoco tiene presupuesto. */
    Optional<List<EventCost>> costs(EventView event, BoxOffice boxOffice) {
        String currency = boxOffice.gross().currency();
        return expenses.findCosts(event.id(), event.promoterId())
                .map(costs -> costs.stream().map(cost -> new EventCost(cost.subcategory(), Money.of(cost.amount(), currency), cost.variable())).toList())
                .or(() -> plans.findByEvent(new EventId(event.id()), PromoterId.of(event.promoterId())).map(plan -> plan.costs(boxOffice)));
    }
}
