package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.shared.domain.valueobject.Money;

/** Reparte la taquilla según lo pactado. El porcentaje del artista va sobre la taquilla que diga su acuerdo. */
public final class SettlementCalculator {

    private SettlementCalculator() {}

    /** @throws FinanceCurrencyMismatchException si el acuerdo y la taquilla están en monedas distintas */
    public static SettlementBreakdown calculate(DealTerms terms, BoxOffice boxOffice, Money ticketingCommission) {
        Money gross = boxOffice.gross();
        requireSameCurrency(terms, gross.currency());
        PercentageBase base = terms.percentageBase();
        Money vat = base.deductsVat() ? boxOffice.vat() : Money.zero(gross.currency());
        Money withoutVat = gross.subtract(vat);
        Money commission = base.deductsCommission() ? Money.min(ticketingCommission, withoutVat) : Money.zero(gross.currency());
        Money net = withoutVat.subtract(commission);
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
        return new SettlementBreakdown(terms.type(), gross, boxOffice.vatRate(), vat, commission, net, guaranteed, percentage, payable);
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
