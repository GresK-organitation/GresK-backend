package com.gresk.modules.musicdna.domain.model;

import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AudienceDnaAggregatorTest {

    private UserMusicDna dnaWithReviews(long reviewCount) {
        MusicDnaSignals signals = new MusicDnaSignals(reviewCount, 0, reviewCount, 0, 0, 0, 1, 0, 0,
                LocalDate.now().minusYears(1), Instant.now().minusSeconds(3600));
        return UserMusicDna.calculate(UserId.of(UUID.randomUUID()), signals);
    }

    @Test
    void promediaCadaDimensionEntreLosPerfiles() {
        UserMusicDna low = dnaWithReviews(1);   // autenticidad 1/1 = 1.0 -> score 10
        UserMusicDna high = dnaWithReviews(10); // autenticidad 10/10 = 1.0 -> score 10 también (autenticidad siempre ratio 1 con solo reviews)

        Map<MusicDnaDimension, BigDecimal> averages = AudienceDnaAggregator.average(List.of(low, high));

        assertEquals(0, averages.get(MusicDnaDimension.AUTENTICIDAD).compareTo(BigDecimal.valueOf(10).setScale(2)));
    }

    @Test
    void devuelveCeroEnTodasLasDimensionesSiLaListaEstaVacia() {
        Map<MusicDnaDimension, BigDecimal> averages = AudienceDnaAggregator.average(List.of());

        for (MusicDnaDimension dimension : MusicDnaDimension.values()) {
            assertEquals(0, averages.get(dimension).compareTo(BigDecimal.ZERO));
        }
    }
}
