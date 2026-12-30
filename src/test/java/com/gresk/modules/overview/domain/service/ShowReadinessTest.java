package com.gresk.modules.overview.domain.service;

import com.gresk.modules.overview.domain.service.ShowReadiness.Facts;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowReadinessTest {

    @Test
    void borradorSinNadaPideFechaYRecintoParaConfirmar() {
        var r = ShowReadiness.evaluate(new Facts("BORRADOR", false, false, false, false, false));

        assertEquals("CONFIRMADO", r.nextStatus());
        assertEquals(2, missing(r).stream().filter(m -> m.required()).count());
        assertTrue(missing(r).stream().anyMatch(m -> m.key().equals("signedContract") && !m.required()),
                "el contrato firmado se avisa pero no es obligatorio");
    }

    @Test
    void confirmadoPideFichaParaAbrirVenta() {
        var r = ShowReadiness.evaluate(new Facts("CONFIRMADO", true, true, false, true, false));

        assertEquals("EN_VENTA", r.nextStatus());
        assertEquals(1, missing(r).stream().filter(m -> m.required()).count());
        assertEquals("listing", missing(r).stream().filter(m -> m.required()).findFirst().orElseThrow().key());
    }

    @Test
    void todoCompletoNoDejaNadaPorHacer() {
        var r = ShowReadiness.evaluate(new Facts("OPCION_HOLD", true, true, true, true, true));

        assertEquals("CONFIRMADO", r.nextStatus());
        assertTrue(missing(r).isEmpty());
    }

    @Test
    void estadosFinalesNoTienenSiguientePaso() {
        assertNull(ShowReadiness.evaluate(new Facts("LIQUIDADO", true, true, true, true, true)).nextStatus());
        assertNull(ShowReadiness.evaluate(new Facts("CANCELADO", true, true, true, true, true)).nextStatus());
    }

    private static List<ShowReadiness.Requirement> missing(ShowReadiness.Result result) {
        return result.requirements().stream().filter(requirement -> !requirement.done()).toList();
    }
}
