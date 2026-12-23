package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidApproxDateException;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Una fecha que quizá solo se recuerda a medias («marzo de 2019», «en 2019»). La precisión dice qué parte de {@code value} vale;
 * el resto se ignora al enseñarla, pero sirve para ordenar y filtrar.
 */
public record ApproxDate(LocalDate value, DatePrecision precision) {

    public ApproxDate {
        Objects.requireNonNull(value, "La fecha es obligatoria");
        Objects.requireNonNull(precision, "La precisión de la fecha es obligatoria");
        if (value.isAfter(LocalDate.now())) throw new InvalidApproxDateException("La fecha no puede ser futura.");
    }
}
