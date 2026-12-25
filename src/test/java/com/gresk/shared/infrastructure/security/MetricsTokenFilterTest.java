package com.gresk.shared.infrastructure.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Que solo abra las métricas y solo con su token se comprueba en {@code ObservabilityIT}. */
class MetricsTokenFilterTest {

    @Test
    void unTokenCortoNoDejaArrancar() {
        assertThatThrownBy(() -> new MetricsTokenFilter("corto")).isInstanceOf(IllegalStateException.class).hasMessageContaining("METRICS_TOKEN");
    }

    @Test
    void sinTokenArrancaIgual() {
        assertThatCode(() -> new MetricsTokenFilter("")).doesNotThrowAnyException();
    }
}
