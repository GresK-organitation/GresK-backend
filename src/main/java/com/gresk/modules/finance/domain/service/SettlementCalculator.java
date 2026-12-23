package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.shared.domain.valueobject.Money;

/** Reparte la taquilla según lo pactado. El porcentaje del artista va siempre sobre la taquilla neta: la bruta menos la comisión de venta. */
public final class SettlementCalculator {

    private SettlementCalculator() {}

    /** @throws FinanceCurrencyMismatchException si el acuerdo y la taquilla están en monedas distintas */
    public static SettlementBreakdown calculate(DealTerms terms, Money grossBoxOffice, Money ticketingCommission) {
        requireSameCurrency(terms, grossBoxOffice.currency());
        Money commission = ticketingCommission.isGreaterThan(grossBoxOffice) ? grossBoxOffice : ticketingCommission;
        Money net = grossBoxOffice.subtract(commission);
        Money guaranteed = terms.guaranteedAmount();
        Money percentage = switch (terms.type()) {
            case FLAT_FEE -> null;
            case VERSUS, DOOR_SPLIT -> net.percentage(terms.artistPercentage());
            case GUARANTEED_MIN_PLUS_PERCENTAGE -> excess(net, terms.revenueThreshold()).percentage(terms.artistPercentage());
        };
        Money payable = switch (terms.type()) {
            case FLAT_FEE -> guaranteed;
            case VERSUS -> Money.max(guaranteed, percentage);
            case DOOR_SPLIT -> percentage;
            case GUARANTEED_MIN_PLUS_PERCENTAGE -> guaranteed.add(percentage);
        };
        return new SettlementBreakdown(terms.type(), grossBoxOffice, net, commission, guaranteed, percentage, payable);
    }

    private static Money excess(Money net, Money threshold) {
        return net.isGreaterThan(threshold) ? net.subtract(threshold) : Money.zero(net.currency());
    }

    private static void requireSameCurrency(DealTerms terms, String currency) {
        if (terms.guaranteedAmount() != null && !terms.guaranteedAmount().currency().equals(currency)) {
            throw new FinanceCurrencyMismatchException(currency, terms.guaranteedAmount().currency());
        }
    }
}
