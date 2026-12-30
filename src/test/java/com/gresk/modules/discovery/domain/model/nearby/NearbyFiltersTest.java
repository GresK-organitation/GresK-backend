package com.gresk.modules.discovery.domain.model.nearby;

import com.gresk.shared.domain.valueobject.Coordinates;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NearbyFiltersTest {

    @Test
    void ampliarTriplicaElRadioSinPasarDe15Km() {
        Instant now = Instant.now();
        NearbyFilters filters = new NearbyFilters(Coordinates.of(41, 2), new SearchRadius(3000), Set.of(), null, now, NearbyDateRange.TODAY.until(now));
        assertThat(filters.widened().radius().meters()).isEqualTo(9000);
        assertThat(filters.widened().widened().radius().meters()).isEqualTo(15_000);
        assertThat(filters.widened().to()).isEqualTo(now.plus(Duration.ofDays(1)));
    }

    @Test
    void elRadioTieneLimites() {
        assertThatThrownBy(() -> new SearchRadius(199)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SearchRadius(15_001)).isInstanceOf(IllegalArgumentException.class);
    }
}
