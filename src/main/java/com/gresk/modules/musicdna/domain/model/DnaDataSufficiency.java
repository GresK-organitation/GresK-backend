package com.gresk.modules.musicdna.domain.model;

/** Cuánto representa el ADN a la persona: con pocos conciertos documentados las notas son casi azar. */
public enum DnaDataSufficiency {

    /** Menos de 3 conciertos. */
    INSUFFICIENT,
    /** De 3 a 9. */
    EMERGING,
    /** 10 o más. */
    ESTABLISHED;

    public static DnaDataSufficiency fromTotalDocumented(long totalDocumented) {
        if (totalDocumented >= 10) return ESTABLISHED;
        if (totalDocumented >= 3) return EMERGING;
        return INSUFFICIENT;
    }
}
