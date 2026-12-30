package com.gresk.modules.musicdna.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DnaDataSufficiencyTest {

    @Test
    void menosDeTresDocumentadosEsInsuficiente() {
        assertEquals(DnaDataSufficiency.INSUFFICIENT, DnaDataSufficiency.fromTotalDocumented(0));
        assertEquals(DnaDataSufficiency.INSUFFICIENT, DnaDataSufficiency.fromTotalDocumented(2));
    }

    @Test
    void entreTresYNueveEsEmergente() {
        assertEquals(DnaDataSufficiency.EMERGING, DnaDataSufficiency.fromTotalDocumented(3));
        assertEquals(DnaDataSufficiency.EMERGING, DnaDataSufficiency.fromTotalDocumented(9));
    }

    @Test
    void diezOMasEsEstablecido() {
        assertEquals(DnaDataSufficiency.ESTABLISHED, DnaDataSufficiency.fromTotalDocumented(10));
        assertEquals(DnaDataSufficiency.ESTABLISHED, DnaDataSufficiency.fromTotalDocumented(1000));
    }
}
