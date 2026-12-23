package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserMusicDnaTest {

    private final UserId userId = UserId.of(UUID.randomUUID());

    @Test
    void calculate_construyeLasSeisDimensionesYLaFraseResumen() {
        Instant createdOneMonthAgo = LocalDate.now(ZoneOffset.UTC).minusMonths(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        MusicDnaSignals signals = new MusicDnaSignals(
                3, 1,           // reviewCount, journalCount -> totalDocumented=4
                2, 1,           // writtenReviewCount, writtenJournalCount
                3, 3,           // totalReviewLikes, totalCustomCriteriaUsage
                2,              // distinctGenresMin2
                2, 0,           // reviewLocalMatches, journalLocalMatches
                LocalDate.now(ZoneOffset.UTC).minusYears(1),
                createdOneMonthAgo
        );

        UserMusicDna dna = UserMusicDna.calculate(userId, signals);

        assertEquals(userId, dna.userId());
        assertEquals("Obsesivo", dna.score(MusicDnaDimension.INTENSIDAD).label());     // 4 docs / 1 mes = 4.0 -> satura en Obsesivo
        assertEquals("Omnívoro", dna.score(MusicDnaDimension.DIVERSIDAD).label());     // 2 géneros / sqrt(4) = 1.0 -> por encima de 0.8
        assertEquals(DnaDataSufficiency.EMERGING, dna.dataSufficiency()); // 4 docs -> [3,9]
        // La frase resumen contiene exactamente 3 adjetivos separados por " · "
        List<String> phraseParts = List.of(dna.summaryPhrase().split(" · "));
        assertEquals(3, phraseParts.size());
    }

    @Test
    void calculate_sinContenidoDevuelveAdnVacioSinDividirPorCero() {
        MusicDnaSignals signals = new MusicDnaSignals(
                0, 0, 0, 0, 0, 0, 0, 0, 0, null, Instant.now());

        UserMusicDna dna = UserMusicDna.calculate(userId, signals);

        assertEquals("Sin datos suficientes", dna.summaryPhrase());
        assertEquals(0, dna.score(MusicDnaDimension.INTENSIDAD).score().compareTo(java.math.BigDecimal.ZERO));
        assertEquals(DnaDataSufficiency.INSUFFICIENT, dna.dataSufficiency());
    }

    @Test
    void calculate_laFraseResumenPriorizaLosTresScoresMasAltos() {
        Instant createdLongAgo = LocalDate.now(ZoneOffset.UTC).minusYears(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        // Autenticidad=1.0 (solo reviews) y Antigüedad alta deberían dominar sobre Localismo=0
        MusicDnaSignals signals = new MusicDnaSignals(
                10, 0,
                10, 0,
                0, 0,
                1,
                0, 0,
                LocalDate.now(ZoneOffset.UTC).minusYears(8),
                createdLongAgo
        );

        UserMusicDna dna = UserMusicDna.calculate(userId, signals);

        assertEquals("Irrefutable", dna.score(MusicDnaDimension.AUTENTICIDAD).label());
        assertTrue(dna.summaryPhrase().contains("Irrefutable"));
    }

    @Test
    void seQuedaAnticuadoALos30Dias() {
        UserMusicDna dna = MusicDnaFixtures.dna(userId, 4);
        assertFalse(dna.isStale(dna.calculatedAt().plus(Duration.ofDays(30))));
        assertTrue(dna.isStale(dna.calculatedAt().plus(Duration.ofDays(31))));
    }

    @Test
    void soloSeComparteAPartirDeTresConciertos() {
        assertFalse(MusicDnaFixtures.dna(userId, 2).isShareable());
        assertTrue(MusicDnaFixtures.dna(userId, 3).isShareable());
    }

    @Test
    void necesitaLasSeisNotas() {
        Map<MusicDnaDimension, DimensionScore> oneScore = Map.of(MusicDnaDimension.LOCALISMO, DimensionScore.none());
        assertThrows(IllegalArgumentException.class,
                () -> new UserMusicDna(userId, oneScore, "", Instant.now(), DnaDataSufficiency.EMERGING));
    }
}
