package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.CalculateSettlementUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.EventRevenue;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.modules.finance.domain.service.SettlementCalculator;
import com.gresk.shared.domain.valueobject.Money;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CalculateSettlementService implements CalculateSettlementUseCase {

    private final FinanceLookup lookup;
    private final SettlementRepository settlements;
    private final EventApi events;
    private final EventEconomics economics;

    @Override
    @Timed("gresk.usecase")
    public SettlementDetails execute(UUID agreementId, UUID promoterId) {
        SettlementAgreement agreement = lookup.agreement(agreementId, promoterId);
        agreement.requireActive();
        SettlementBreakdown breakdown = breakdown(agreement);
        Settlement settlement = settlements.findCurrent(agreement.getId()).map(current -> {
            current.recalculate(breakdown);
            return current;
        }).orElseGet(() -> Settlement.create(agreement, breakdown));
        return new SettlementDetails(settlements.save(settlement), agreement);
    }

    private SettlementBreakdown breakdown(SettlementAgreement agreement) {
        EventView event = events.getOwned(agreement.getEventId().value(), agreement.getPromoterId().value());
        EventRevenue revenue = economics.revenue(event);
        Money commission = economics.costs(event, revenue).orElse(List.of()).stream()
                .filter(cost -> cost.subcategory() == CostSubcategory.TICKETING_COMMISSION).map(EventCost::amount)
                .reduce(Money.zero(revenue.grossBoxOffice().currency()), Money::add);
        return SettlementCalculator.calculate(agreement.getTerms(), revenue.grossBoxOffice(), commission);
    }
}
