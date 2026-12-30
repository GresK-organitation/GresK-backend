package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Un coste previsto: el total si es fijo, o lo que cuesta por cada asistente. */
public record CostLineItem(CostCategory category, String label, BigDecimal amount, CostNature nature) {

    public CostLineItem {
        if (category == null || nature == null) throw new InvalidShowDataException("El coste necesita una categoría y un tipo.");
        if (label == null || label.isBlank()) throw new InvalidShowDataException("El coste necesita un nombre.");
        if (amount == null || amount.signum() < 0) throw new InvalidShowDataException("El importe de un coste no puede ser negativo.");
    }

    /** @param attendance la asistencia prevista, que solo cuenta si el coste es por asistente */
    public BigDecimal total(BigDecimal attendance) {
        return (nature == CostNature.FIXED ? amount : amount.multiply(attendance)).setScale(2, RoundingMode.HALF_UP);
    }
}
