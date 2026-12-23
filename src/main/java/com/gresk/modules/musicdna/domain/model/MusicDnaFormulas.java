package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/** De lo que ha documentado una persona a un ratio por dimensión. Presuponen que hay al menos un concierto documentado. */
final class MusicDnaFormulas {

    private static final int SCALE = 10;

    private MusicDnaFormulas() {}

    static BigDecimal ratio(MusicDnaDimension dimension, MusicDnaSignals signals) {
        return switch (dimension) {
            case INTENSIDAD -> intensidad(signals);
            case DIVERSIDAD -> diversidad(signals);
            case CRITICIDAD -> criticidad(signals);
            case LOCALISMO -> localismo(signals);
            case ANTIGUEDAD -> antiguedadYears(signals);
            case AUTENTICIDAD -> autenticidad(signals);
        };
    }

    /** Conciertos documentados por mes en GresK. */
    static BigDecimal intensidad(MusicDnaSignals signals) {
        long monthsActive = Math.max(1, ChronoUnit.MONTHS.between(
                signals.userCreatedAt().atZone(ZoneOffset.UTC).toLocalDate(),
                LocalDate.now(ZoneOffset.UTC)));
        return divide(BigDecimal.valueOf(signals.totalDocumented()), BigDecimal.valueOf(monthsActive));
    }

    /** Géneros repetidos frente a la raíz del total, para no penalizar a quien documenta mucho. */
    static BigDecimal diversidad(MusicDnaSignals signals) {
        BigDecimal sqrtTotal = BigDecimal.valueOf(Math.sqrt(signals.totalDocumented()));
        return divide(BigDecimal.valueOf(signals.distinctGenresMin2()), sqrtTotal);
    }

    /** Cuánto escribe (40 %), cuánto gusta lo que escribe (40 %) y cuántos criterios propios usa (20 %). */
    static BigDecimal criticidad(MusicDnaSignals signals) {
        long writtenDocs = signals.writtenReviewCount() + signals.writtenJournalCount();

        BigDecimal writtenRatio = divide(BigDecimal.valueOf(writtenDocs), BigDecimal.valueOf(signals.totalDocumented()));
        BigDecimal utilityRatio = divide(BigDecimal.valueOf(signals.totalReviewLikes()), BigDecimal.valueOf(writtenDocs));
        BigDecimal customRatio  = divide(BigDecimal.valueOf(signals.totalCustomCriteriaUsage()), BigDecimal.valueOf(writtenDocs));

        return writtenRatio.multiply(new BigDecimal("0.4"))
                .add(utilityRatio.multiply(new BigDecimal("0.4")))
                .add(customRatio.multiply(new BigDecimal("0.2")));
    }

    /** Parte de los conciertos que son en su ciudad. */
    static BigDecimal localismo(MusicDnaSignals signals) {
        long localMatches = signals.reviewLocalMatches() + signals.journalLocalMatches();
        return divide(BigDecimal.valueOf(localMatches), BigDecimal.valueOf(signals.totalDocumented()));
    }

    /** Años desde el concierto más antiguo. */
    static BigDecimal antiguedadYears(MusicDnaSignals signals) {
        if (signals.oldestDocumentedDate() == null) return BigDecimal.ZERO;
        long days = ChronoUnit.DAYS.between(signals.oldestDocumentedDate(), LocalDate.now(ZoneOffset.UTC));
        if (days <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(days).divide(new BigDecimal("365.25"), SCALE, RoundingMode.HALF_UP);
    }

    /** Parte de lo documentado que son reseñas y no entradas del diario. */
    static BigDecimal autenticidad(MusicDnaSignals signals) {
        return divide(BigDecimal.valueOf(signals.reviewCount()), BigDecimal.valueOf(signals.totalDocumented()));
    }

    private static BigDecimal divide(BigDecimal numerator, BigDecimal denominator) {
        if (denominator.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return numerator.divide(denominator, SCALE, RoundingMode.HALF_UP);
    }
}
