package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.domain.exception.InvalidWithholdingException;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WithholdingTest {

    @ParameterizedTest
    @CsvSource(value = {
            "IRPF_DOMESTIC, -, 100.10, 15, 15.02, 85.08",
            "IRPF_DOMESTIC, 7, 333.33, 7, 23.33, 310.00",
            "IRPF_DOMESTIC, 0, 100, 0, 0, 100",
            "IRPF_DOMESTIC, 100, 100, 100, 100, 0",
            "IRNR_NON_RESIDENT, -, 1000, 24, 240, 760",
            "IRNR_NON_RESIDENT, 19, 0.05, 19, 0.01, 0.04",
            "EU_REVERSE_CHARGE, -, 1000, 0, 0, 1000",
            "NONE, 15, 1000, 0, 0, 1000"}, nullValues = "-")
    void retieneYElRestoLoCobraElArtista(WithholdingKind kind, BigDecimal rate, BigDecimal base, BigDecimal applied, BigDecimal withheld, BigDecimal net) {
        Withholding withholding = Withholding.of(Money.of(base, "EUR"), kind, rate, "Convenio");
        assertThat(withholding.ratePercentage()).isEqualByComparingTo(applied);
        assertThat(withholding.withheldAmount()).isEqualTo(Money.of(withheld, "EUR"));
        assertThat(withholding.netAmount()).isEqualTo(Money.of(net, "EUR"));
        assertThat(withholding.netAmount().add(withholding.withheldAmount())).isEqualTo(withholding.taxBase());
        assertThat(withholding.exemptionReason()).isEqualTo(kind == WithholdingKind.NONE ? null : "Convenio");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "100.01"})
    void fueraDeRango_seRechaza(BigDecimal rate) {
        assertThatThrownBy(() -> Withholding.of(Money.zero("EUR"), WithholdingKind.IRPF_DOMESTIC, rate, null)).isInstanceOf(InvalidWithholdingException.class);
    }
}
