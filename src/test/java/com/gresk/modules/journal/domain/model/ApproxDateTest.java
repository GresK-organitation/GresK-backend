package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidApproxDateException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApproxDateTest {

    @Test
    void noAdmiteFechasFuturas() {
        LocalDate today = LocalDate.now();
        assertThat(new ApproxDate(today, DatePrecision.EXACT_DATE).value()).isEqualTo(today);
        assertThatThrownBy(() -> new ApproxDate(today.plusDays(1), DatePrecision.YEAR)).isInstanceOf(InvalidApproxDateException.class);
    }
}
