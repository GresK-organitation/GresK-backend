package com.gresk.shared.domain.valueobject;

import com.gresk.shared.domain.exception.InvalidMoneyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @ParameterizedTest
    @CsvSource({"10, 10.00", "0.125, 0.12", "0.135, 0.14", "0.1251, 0.13", "2.675, 2.68", "2.665, 2.66", "0.005, 0.00", "0, 0.00"})
    void importe_seRedondeaAlCentimoPar(BigDecimal amount, String expected) {
        assertThat(euros(amount).amount()).hasToString(expected);
    }

    @ParameterizedTest
    @CsvSource({"100.00, 21, 21.00", "0.05, 10, 0.00", "0.15, 10, 0.02", "33.33, 33.33, 11.11", "1234.56, 0, 0.00", "80.10, 100, 80.10", "99.99, 5.2, 5.20"})
    void percentage_redondeaElResultado(BigDecimal amount, BigDecimal rate, String expected) {
        assertThat(euros(amount).percentage(rate).amount()).hasToString(expected);
    }

    @Test
    void operaciones_entreImportesDeLaMismaMoneda() {
        Money ten = euros("10");
        assertThat(ten.add(euros("0.10"))).isEqualTo(euros("10.1"));
        assertThat(ten.subtract(ten)).isEqualTo(Money.zero("EUR"));
        assertThat(ten.multiply(3)).isEqualTo(euros("30"));
        assertThat(ten.multiply(new BigDecimal("0.3333"))).isEqualTo(euros("3.33"));
        assertThat(Money.max(ten, euros("9.99"))).isEqualTo(ten);
        assertThat(Money.max(euros("9.99"), ten)).isEqualTo(ten);
        assertThat(Money.zero("EUR").isZero()).isTrue();
        assertThat(ten.isZero()).isFalse();
    }

    @Test
    void sinIva_quitaElQueYaLlevaDentro() {
        assertThat(euros("16324").withoutVat(BigDecimal.TEN)).isEqualTo(euros("14840"));
        assertThat(euros("20").withoutVat(new BigDecimal("21.00"))).isEqualTo(euros("16.53"));
        assertThat(euros("20").withoutVat(BigDecimal.ZERO)).isEqualTo(euros("20"));
    }

    @Test
    void monedasDistintas_noSeMezclan() {
        Money dollars = Money.of(BigDecimal.ONE, "USD");
        assertThatThrownBy(() -> euros("1").add(dollars)).isInstanceOf(InvalidMoneyException.class);
        assertThatThrownBy(() -> euros("1").subtract(dollars)).isInstanceOf(InvalidMoneyException.class);
        assertThatThrownBy(() -> euros("1").isGreaterThan(dollars)).isInstanceOf(InvalidMoneyException.class);
    }

    @Test
    void negativoOSinImporte_noVale() {
        assertThatThrownBy(() -> euros("-0.01")).isInstanceOf(InvalidMoneyException.class);
        assertThatThrownBy(() -> euros("1").subtract(euros("1.01"))).isInstanceOf(InvalidMoneyException.class);
        assertThatThrownBy(() -> Money.of(null, "EUR")).isInstanceOf(InvalidMoneyException.class);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "€", "eur", "EURO"})
    void moneda_tieneQueSerUnCodigoIso(String currency) {
        assertThatThrownBy(() -> Money.of(BigDecimal.ONE, currency)).isInstanceOf(InvalidMoneyException.class);
    }

    private static Money euros(String amount) {
        return euros(new BigDecimal(amount));
    }

    private static Money euros(BigDecimal amount) {
        return Money.of(amount, "EUR");
    }
}
