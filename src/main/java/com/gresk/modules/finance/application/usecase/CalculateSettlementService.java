package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.CalculateSettlementUseCase;
import com.gresk.modules.finance.domain.exception.TicketingCommissionMissingException;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.modules.finance.domain.service.SettlementCalculator;
import com.gresk.shared.domain.valueobject.Money;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CalculateSettlementService implements CalculateSettlementUseCase {

    private final FinanceLookup lookup;
    private final SettlementRepository settlements;
    private final EventApi events;
    private final EventEconomics economics;
    private final SettlementViews views;

    @Override
    @Timed("gresk.usecase")
    public SettlementDetails execute(UUID agreementId, UUID promoterId, BigDecimal ticketingCommission) {
        SettlementAgreement agreement = lookup.agreement(agreementId, promoterId);
        agreement.requireActive();
        SettlementBreakdown breakdown = breakdown(agreement, ticketingCommission);
        Settlement settlement = settlements.findCurrent(agreement.getId()).map(current -> {
            current.recalculate(breakdown);
            return current;
        }).orElseGet(() -> Settlement.create(agreement, breakdown));
        return views.of(settlements.save(settlement));
    }

    private SettlementBreakdown breakdown(SettlementAgreement agreement, BigDecimal ticketingCommission) {
        EventView event = events.getOwned(agreement.getEventId().value(), agreement.getPromoterId().value());
        BoxOffice boxOffice = economics.boxOffice(event);
        String currency = boxOffice.gross().currency();
        Money commission = ticketingCommission != null ? Money.of(ticketingCommission, currency)
                : recordedCommission(event, boxOffice).orElseGet(() -> assumeNone(agreement.getTerms(), boxOffice));
        return SettlementCalculator.calculate(agreement.getTerms(), boxOffice, commission);
    }

    /** La de los gastos de la producción o la del presupuesto; vacío si nadie la ha apuntado. */
    private Optional<Money> recordedCommission(EventView event, BoxOffice boxOffice) {
        return economics.costs(event, boxOffice).orElse(List.of()).stream()
                .filter(cost -> cost.subcategory() == CostSubcategory.TICKETING_COMMISSION).map(EventCost::amount).reduce(Money::add);
    }

    /** Cero solo cuando da igual: sin ventas, o si lo que cobra el artista no depende de ella. */
    private static Money assumeNone(DealTerms terms, BoxOffice boxOffice) {
        if (terms.needsTicketingCommission() && !boxOffice.gross().isZero()) throw new TicketingCommissionMissingException();
        return Money.zero(boxOffice.gross().currency());
    }
}
