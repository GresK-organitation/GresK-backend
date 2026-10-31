package com.gresk.modules.artist.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ArtistFeeTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "1500           | 1500   | 1500",
            "2500 EUR       | 2500   | 2500",
            "12.000€        | 12000  | 12000",
            "800–1.200€     | 800    | 1200",
            "1.500-2.500 €  | 1500   | 2500",
            "1.234,50       | 1234.50| 1234.50",
            "2k             | 2000   | 2000",
            "1,5K - 3k      | 1500   | 3000",
            "Desde 800      | 800    | 800",
    })
    void parsesAmountsIntoARange(String text, String min, String max) {
        var range = ArtistFee.of(text).range();

        assertThat(range).isPresent();
        assertThat(range.get().min()).isEqualByComparingTo(new BigDecimal(min.trim()));
        assertThat(range.get().max()).isEqualByComparingTo(new BigDecimal(max.trim()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"a convenir", "consultar", "gratis"})
    void textWithoutFiguresHasNoRange(String text) {
        assertThat(ArtistFee.of(text).range()).isEmpty();
    }

    @Test
    void absurdlyLargeAmountsAreIgnored() {
        assertThat(ArtistFee.of("99999999999999").range()).isEmpty();
    }
}
