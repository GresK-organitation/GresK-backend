package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Percentage;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShowValueObjectsTest {

    private static CostLineItem cost(String amount, CostNature nature) {
        return new CostLineItem(CostCategory.OTHER, "Coste", new BigDecimal(amount), nature);
    }

    private static FinancialViabilityReport simulate(String price, int sellout, int capacity, CostLineItem... costs) {
        return new FinancialSimulation(List.of(costs), new RevenueAssumptions(new BigDecimal(price), Percentage.of(sellout), "EUR"))
                .calculateBreakEven(capacity);
    }

    @Test
    void simulacion_calculaElPuntoDeEquilibrio() {
        FinancialViabilityReport report = simulate("20", 80, 500, cost("2000", CostNature.FIXED), cost("2", CostNature.VARIABLE_PER_ATTENDEE));

        assertThat(report).isEqualTo(new FinancialViabilityReport(new BigDecimal("2000.00"), new BigDecimal("2.00"), new BigDecimal("18.00"),
                112, new BigDecimal("22.40"), 400, new BigDecimal("8000.00"), new BigDecimal("5200.00"), new BigDecimal("72.00"), true));
    }

    @Test
    void simulacion_siCadaEntradaPierdeDineroNoHayEquilibrio() {
        FinancialViabilityReport report = simulate("2", 100, 100, cost("3", CostNature.VARIABLE_PER_ATTENDEE));

        assertThat(report.breakEvenAttendees()).isNull();
        assertThat(report.marginOfSafetyPercent()).isNull();
        assertThat(report.projectedProfit()).isEqualTo("-100.00");
        assertThat(report.viable()).isFalse();
    }

    @Test
    void simulacion_equilibrioImposibleNoSaleViable() {
        FinancialViabilityReport report = simulate("0.01", 0, 100, cost("9999999999", CostNature.FIXED));

        assertThat(report.breakEvenAttendees()).isEqualTo(Integer.MAX_VALUE);
        assertThat(report.viable()).isFalse();
        assertThat(report.marginOfSafetyPercent()).isNull();
    }

    @Test
    void datosNoValidos_seRechazan() {
        List<ThrowingCallable> invalid = List.of(
                () -> cost("-1", CostNature.FIXED),
                () -> new CostLineItem(null, "x", BigDecimal.ONE, CostNature.FIXED),
                () -> new CostLineItem(CostCategory.OTHER, " ", BigDecimal.ONE, CostNature.FIXED),
                () -> new RevenueAssumptions(BigDecimal.ZERO, Percentage.of(1), "EUR"),
                () -> new RevenueAssumptions(BigDecimal.ONE, null, "EUR"),
                () -> new RevenueAssumptions(BigDecimal.ONE, Percentage.of(1), ""),
                () -> new FinancialSimulation(null, null),
                () -> new HoldWindow(Instant.EPOCH, Instant.EPOCH),
                () -> SettlementSummary.of(-1, BigDecimal.ONE, BigDecimal.ONE),
                () -> SettlementSummary.of(1, null, BigDecimal.ONE),
                () -> new VenueBooking(null, "Sala", "P", "P", 1, null, null, null, null, null),
                () -> new VenueBooking(VenueId.generate(), "Sala", "", "P", 1, null, null, null, null, null),
                () -> new VenueBooking(VenueId.generate(), "Sala", "P", "P", 0, null, null, null, null, null),
                () -> ShowLogEntry.record(ShowId.generate(), LogEntryType.NOTE, "yo", " ", null, null));
        assertThat(invalid).allSatisfy(creation -> assertThatThrownBy(creation).isInstanceOf(InvalidShowDataException.class));
    }
}
