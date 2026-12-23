package com.gresk.modules.musicdna.domain.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Lo que ha documentado una persona, en reseñas y en su diario, contado para calcular su ADN musical.
 *
 * @param writtenReviewCount       reseñas con comentario
 * @param writtenJournalCount      entradas del diario con notas
 * @param totalReviewLikes         «me gusta» recibidos en sus reseñas
 * @param totalCustomCriteriaUsage criterios de valoración propios usados en el diario
 * @param distinctGenresMin2       géneros en los que ha documentado dos conciertos o más
 * @param reviewLocalMatches       reseñas de conciertos en su ciudad
 * @param journalLocalMatches      entradas del diario en su ciudad
 * @param oldestDocumentedDate     fecha del concierto más antiguo, o {@code null} si no hay ninguno
 */
public record MusicDnaSignals(long reviewCount, long journalCount, long writtenReviewCount, long writtenJournalCount,
                              long totalReviewLikes, long totalCustomCriteriaUsage, int distinctGenresMin2, long reviewLocalMatches,
                              long journalLocalMatches, LocalDate oldestDocumentedDate, Instant userCreatedAt) {

    public long totalDocumented() {
        return reviewCount + journalCount;
    }
}
