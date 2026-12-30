package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidRatingCriterionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RatingCriterionTest {

    @Test
    void recortaLosEspaciosDelNombre() {
        assertThat(new RatingCriterion("  luces  ", 4)).isEqualTo(new RatingCriterion("luces", 4));
    }

    @Test
    void elNombreEsObligatorioYTieneUnMaximo() {
        for (String label : new String[] {null, "  ", "a".repeat(61)}) {
            assertThatThrownBy(() -> new RatingCriterion(label, 3)).isInstanceOf(InvalidRatingCriterionException.class);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void laNotaVaDe1A5(int value) {
        assertThatThrownBy(() -> new RatingCriterion("luces", value)).isInstanceOf(InvalidRatingCriterionException.class);
    }
}
