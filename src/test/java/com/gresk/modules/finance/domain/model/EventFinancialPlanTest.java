package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.exception.CostLineNotFoundException;
import com.gresk.modules.finance.domain.exception.InvalidCostLineException;
import com.gresk.modules.finance.domain.exception.InvalidFinancialPlanException;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.BudgetDeviation;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.CostType;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventFinancialPlanTest {

    private final EventFinancialPlan plan = EventFinancialPlan.create(PromoterId.of(UUID.randomUUID()), new EventId(UUID.randomUUID()), null);

    @Test
    void sinUmbral_avisaAPartirDel10() {
        assertThat(plan.getDeviationThresholdPercentage()).isEqualByComparingTo("10");
        assertThatThrownBy(() -> EventFinancialPlan.create(plan.getPromoterId(), plan.getEventId(), new BigDecimal("101"))).isInstanceOf(InvalidFinancialPlanException.class);
    }

    @Test
    void cambiarUnCoste_loDejaEnSuSitio() {
        CostLine room = fixed("Sala", "100");
        CostLine sound = fixed("Sonido", "50");
        plan.addCostLine(room);
        plan.addCostLine(sound);
        CostLine cheaper = new CostLine(room.id(), CostType.FIXED, CostSubcategory.VENUE_RENTAL, "Sala", euros("80"), null);
        plan.updateCostLine(cheaper);
        assertThat(plan.getCostLines()).containsExactly(cheaper, sound);
        plan.removeCostLine(room.id());
        assertThat(plan.getCostLines()).containsExactly(sound);
        assertThatThrownBy(() -> plan.removeCostLine(room.id())).isInstanceOf(CostLineNotFoundException.class);
        assertThatThrownBy(() -> plan.updateCostLine(cheaper)).isInstanceOf(CostLineNotFoundException.class);
    }

    @Test
    void losCostesVariables_dependenDeLaTaquilla() {
        plan.addCostLine(new CostLine(CostLineId.generate(), CostType.VARIABLE, CostSubcategory.SGAE_ROYALTIES, null, null, new BigDecimal("8.5")));
        plan.addCostLine(new CostLine(CostLineId.generate(), CostType.VARIABLE, CostSubcategory.TICKETING_COMMISSION, null, null, BigDecimal.TEN));
        plan.addCostLine(new CostLine(CostLineId.generate(), CostType.VARIABLE, CostSubcategory.OTHER, null, euros("30"), null));
        plan.addCostLine(fixed("Sala", "100"));
        // 135,80 € con IVA son 123,45 € sin él. La comisión de venta va sobre lo que paga el público.
        assertThat(plan.costs(new BoxOffice(euros("135.80"), BigDecimal.TEN, 5))).containsExactly(new EventCost(CostSubcategory.SGAE_ROYALTIES, euros("10.49"), true),
                new EventCost(CostSubcategory.TICKETING_COMMISSION, euros("13.58"), true),
                new EventCost(CostSubcategory.OTHER, euros("30"), true), new EventCost(CostSubcategory.VENUE_RENTAL, euros("100"), false));
    }

    @ParameterizedTest
    @CsvSource(value = {"FIXED, OTHER, -, 5", "FIXED, OTHER, 10, 5", "VARIABLE, OTHER, -, -", "VARIABLE, OTHER, -, 100.01", "-, OTHER, 1, -", "FIXED, -, 1, -"},
            nullValues = "-")
    void costesQueNoCuadran_seRechazan(CostType type, CostSubcategory subcategory, String amount, BigDecimal percentage) {
        assertThatThrownBy(() -> new CostLine(CostLineId.generate(), type, subcategory, null, amount == null ? null : euros(amount), percentage))
                .isInstanceOf(InvalidCostLineException.class);
    }

    @ParameterizedTest
    @CsvSource(value = {"100, 110, 10.00, false", "100, 110.01, 10.01, true", "100, 89.99, -10.01, true", "100, 100, 0.00, false", "3, 4, 33.33, true",
            "0, 50, -, false", "-, 50, -, false"}, nullValues = "-")
    void laDesviacion_seComparaSinIva(String budgeted, String invoiced, BigDecimal percentage, boolean exceeds) {
        BudgetDeviation deviation = BudgetDeviation.between(budgeted == null ? null : euros(budgeted), euros(invoiced), BigDecimal.TEN);
        assertThat(deviation.percentage()).isEqualTo(percentage);
        assertThat(deviation.exceedsThreshold()).isEqualTo(exceeds);
    }

    private static CostLine fixed(String description, String amount) {
        return new CostLine(CostLineId.generate(), CostType.FIXED, CostSubcategory.VENUE_RENTAL, description, euros(amount), null);
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }
}
