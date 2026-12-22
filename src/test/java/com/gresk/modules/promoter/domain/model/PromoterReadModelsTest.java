package com.gresk.modules.promoter.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PromoterReadModelsTest {

    @Test
    void elPrecioEsElDelDescuentoCuandoLoHay() {
        assertThat(event(null, 10, 5).price()).isEqualByComparingTo("20");
        assertThat(event(new BigDecimal("12"), 10, 5).price()).isEqualByComparingTo("12");
    }

    @Test
    void sinAforoLaConversionEsCero() {
        assertThat(event(null, 0, 5).conversionRate()).isZero();
        assertThat(event(null, 200, 50).conversionRate()).isEqualTo(25);
    }

    @Test
    void laParteDeAsistentesVerificadosVaDeCeroAUno() {
        assertThat(lead(4, 1).verifiedAttendeeShare()).isEqualTo(0.25);
        assertThat(lead(0, 0).verifiedAttendeeShare()).isZero();
    }

    private static PromoterEvent event(BigDecimal discounted, int capacity, long sold) {
        return new PromoterEvent(UUID.randomUUID(), null, "Concierto", null, null, null, "DRAFT", capacity, sold, BigDecimal.ZERO,
                new BigDecimal("20"), discounted, null, "img", 0, new PromoterEvent.FlashDeal(false, false, null, null, null, null, null));
    }

    private static CityDemandLead lead(long votes, long verified) {
        return new CityDemandLead(UUID.randomUUID(), "Grupo", "img", "girona", "Girona", votes, verified);
    }
}
