package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ProfitAndLossCalculatorTest {

    @Test
    void sumaPorTipoYRestaDeLaTaquilla() {
        ProfitAndLoss result = ProfitAndLossCalculator.calculate(new BoxOffice(euros("1000.10"), BigDecimal.ZERO, 50), List.of(
                new EventCost(CostSubcategory.PRODUCTION, euros("300.05"), false), new EventCost(CostSubcategory.PRODUCTION, euros("0.05"), true),
                new EventCost(CostSubcategory.SGAE_ROYALTIES, euros("85.01"), true)));
        assertThat(result.fixedCosts()).isEqualTo(euros("300.05"));
        assertThat(result.variableCosts()).isEqualTo(euros("85.06"));
        assertThat(result.netProfit()).isEqualTo("614.99");
        assertThat(result.costs()).containsOnly(Map.entry(CostSubcategory.PRODUCTION, euros("300.10")), Map.entry(CostSubcategory.SGAE_ROYALTIES, euros("85.01")));
        assertThat(result.costs().values().stream().reduce(Money.zero("EUR"), Money::add)).isEqualTo(result.fixedCosts().add(result.variableCosts()));
        assertThat(result.boxOffice().ticketsSold()).isEqualTo(50);
    }

    @Test
    void elIvaDeLaTaquillaNoEsBeneficio() {
        ProfitAndLoss result = ProfitAndLossCalculator.calculate(new BoxOffice(euros("16324"), BigDecimal.TEN, 800),
                List.of(new EventCost(CostSubcategory.OTHER, euros("14474.71"), false)));
        assertThat(result.boxOffice().vat()).isEqualTo(euros("1484"));
        assertThat(result.netRevenue()).isEqualTo(euros("14840"));
        assertThat(result.netProfit()).isEqualTo("365.29");
    }

    @Test
    void sePuedePerderDinero() {
        assertThat(ProfitAndLossCalculator.calculate(new BoxOffice(euros("10"), BigDecimal.ZERO, 1), List.of(new EventCost(CostSubcategory.OTHER, euros("30"), false)))
                .netProfit()).isEqualTo("-20.00");
    }

    @Test
    void sinCostes_quedaLaTaquilla() {
        ProfitAndLoss result = ProfitAndLossCalculator.calculate(new BoxOffice(euros("10"), BigDecimal.ZERO, 1), List.of());
        assertThat(result.netProfit()).isEqualTo("10.00");
        assertThat(result.costs()).isEmpty();
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }
}
