package com.gresk.modules.finance.domain.model.valueobject;

/** Cómo se reparte la taquilla con el artista. */
public enum SettlementDealType {
    /** Caché fijo, sin relación con la taquilla. */
    FLAT_FEE,
    /** Lo que sea mayor: un mínimo garantizado o un porcentaje de la taquilla neta. */
    VERSUS,
    /** Un porcentaje de la taquilla neta, sin mínimo. */
    DOOR_SPLIT,
    /** Un mínimo garantizado más un porcentaje de lo que la taquilla neta pase de un umbral. */
    GUARANTEED_MIN_PLUS_PERCENTAGE;

    boolean hasGuarantee() {
        return this != DOOR_SPLIT;
    }

    boolean hasPercentage() {
        return this != FLAT_FEE;
    }

    boolean hasThreshold() {
        return this == GUARANTEED_MIN_PLUS_PERCENTAGE;
    }
}
