package com.gresk.modules.finance.domain.service;

import com.gresk.modules.finance.domain.exception.FinanceCurrencyMismatchException;
import com.gresk.modules.finance.domain.exception.InvalidDealTermsException;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SettlementCalculatorTest {

    @ParameterizedTest(name = "{0}: {1} garantizado, {2} %, umbral {3}, taquilla {4}, comisión {5} -> {8}")
    @CsvSource(value = {
            "FLAT_FEE, 500, -, -, 1000, 100, 900, -, 500",
            "FLAT_FEE, 500, -, -, 0, 0, 0, -, 500",
            "VERSUS, 500, 70, -, 1000, 0, 1000, 700, 700",
            "VERSUS, 500, 70, -, 700, 0, 700, 490, 500",
            "VERSUS, 700, 70, -, 1000, 0, 1000, 700, 700",
            "VERSUS, 500, 33.33, -, 1234.56, 61.73, 1172.83, 390.90, 500",
            "DOOR_SPLIT, -, 33.33, -, 1000, 0, 1000, 333.30, 333.30",
            "DOOR_SPLIT, -, 50, -, 0.05, 0, 0.05, 0.02, 0.02",
            "DOOR_SPLIT, -, 100, -, 100, 150, 0, 0, 0",
            "GUARANTEED_MIN_PLUS_PERCENTAGE, 1000, 50, 5000, 8000, 500, 7500, 1250, 2250",
            "GUARANTEED_MIN_PLUS_PERCENTAGE, 1000, 50, 5000, 5000, 0, 5000, 0, 1000",
            "GUARANTEED_MIN_PLUS_PERCENTAGE, 1000, 50, 5000, 4000, 0, 4000, 0, 1000"}, nullValues = "-")
    void repartoSegunElAcuerdo(SettlementDealType type, BigDecimal guaranteed, BigDecimal percentage, BigDecimal threshold, BigDecimal gross,
                               BigDecimal commission, BigDecimal net, BigDecimal percentageComponent, BigDecimal payable) {
        SettlementBreakdown breakdown = SettlementCalculator.calculate(new DealTerms(type, euros(guaranteed), percentage, euros(threshold), null),
                new BoxOffice(euros(gross), BigDecimal.ZERO, 1), euros(commission));
        assertThat(breakdown.netBoxOffice()).isEqualTo(euros(net));
        assertThat(breakdown.netBoxOffice().add(breakdown.ticketingCommissionDeducted())).isEqualTo(breakdown.grossBoxOffice());
        assertThat(breakdown.guaranteedComponent()).isEqualTo(euros(guaranteed));
        assertThat(breakdown.percentageComponent()).isEqualTo(euros(percentageComponent));
        assertThat(breakdown.artistPayable()).isEqualTo(euros(payable));
    }

    /** 1.100 € de taquilla con el 10 % de IVA y 100 € de comisión, al 70 %. */
    @ParameterizedTest(name = "{0}: IVA {1}, comisión {2}, base {3} -> {4}")
    @CsvSource({"NET_BOX_OFFICE, 100, 100, 900, 630", "BOX_OFFICE_WITHOUT_VAT, 100, 0, 1000, 700", "GROSS_BOX_OFFICE, 0, 0, 1100, 770"})
    void elPorcentajeVaSobreLoQueDigaElContrato(PercentageBase base, BigDecimal vat, BigDecimal commission, BigDecimal net, BigDecimal payable) {
        SettlementBreakdown breakdown = SettlementCalculator.calculate(new DealTerms(SettlementDealType.DOOR_SPLIT, null, new BigDecimal("70"), null, base),
                new BoxOffice(euros(new BigDecimal("1100")), BigDecimal.TEN, 50), euros(new BigDecimal("100")));
        assertThat(breakdown.ticketVatRate()).isEqualByComparingTo("10");
        assertThat(breakdown.vatDeducted()).isEqualTo(euros(vat));
        assertThat(breakdown.ticketingCommissionDeducted()).isEqualTo(euros(commission));
        assertThat(breakdown.netBoxOffice()).isEqualTo(euros(net));
        assertThat(breakdown.artistPayable()).isEqualTo(euros(payable));
    }

    @Test
    void sinPorcentaje_laBaseNoCuenta() {
        assertThat(new DealTerms(SettlementDealType.FLAT_FEE, euros(BigDecimal.TEN), null, null, PercentageBase.GROSS_BOX_OFFICE).percentageBase())
                .isEqualTo(PercentageBase.NET_BOX_OFFICE);
    }

    @Test
    void enOtraMoneda_noSeMezcla() {
        DealTerms terms = new DealTerms(SettlementDealType.FLAT_FEE, Money.of(BigDecimal.TEN, "USD"), null, null, null);
        assertThatThrownBy(() -> SettlementCalculator.calculate(terms, new BoxOffice(Money.zero("EUR"), BigDecimal.TEN, 0), Money.zero("EUR"))).isInstanceOf(FinanceCurrencyMismatchException.class);
    }

    @ParameterizedTest
    @CsvSource(value = {"-, 500, -, -", "FLAT_FEE, -, -, -", "FLAT_FEE, 500, 10, -", "VERSUS, 500, -, -", "VERSUS, 500, 10, 1", "DOOR_SPLIT, 500, 10, -",
            "DOOR_SPLIT, -, 100.01, -", "DOOR_SPLIT, -, -1, -", "GUARANTEED_MIN_PLUS_PERCENTAGE, 500, 10, -"}, nullValues = "-")
    void cadaTipo_llevaSoloSusDatos(SettlementDealType type, BigDecimal guaranteed, BigDecimal percentage, BigDecimal threshold) {
        assertThatThrownBy(() -> new DealTerms(type, euros(guaranteed), percentage, euros(threshold), null)).isInstanceOf(InvalidDealTermsException.class);
    }

    private static Money euros(BigDecimal amount) {
        return amount == null ? null : Money.of(amount, "EUR");
    }
}
