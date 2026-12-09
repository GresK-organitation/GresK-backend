package com.gresk.modules.discovery.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CitySlugTest {

    @Test
    void fromRaw_normalizaAscii() {
        assertEquals("madrid", CitySlug.fromRaw("Madrid").value());
    }

    @Test
    void fromRaw_quitaAcentos() {
        assertEquals("malaga", CitySlug.fromRaw("Málaga").value());
        assertEquals("logrono", CitySlug.fromRaw("Logroño").value());
    }

    @Test
    void fromRaw_multiPalabraConPuntuacion() {
        assertEquals("a-coruna", CitySlug.fromRaw("A Coruña").value());
        assertEquals("vitoria-gasteiz", CitySlug.fromRaw("Vitoria-Gasteiz").value());
    }

    @Test
    void fromRaw_espaciosYMayusculasMezcladas() {
        assertEquals("san-sebastian", CitySlug.fromRaw("  SAN sebastián  ").value());
    }

    @Test
    void fromRaw_blancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> CitySlug.fromRaw(""));
        assertThrows(IllegalArgumentException.class, () -> CitySlug.fromRaw("   "));
        assertThrows(IllegalArgumentException.class, () -> CitySlug.fromRaw(null));
    }

    @Test
    void constructor_rechazaValorInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new CitySlug("Madrid"));
        assertThrows(IllegalArgumentException.class, () -> new CitySlug("-madrid"));
        assertThrows(IllegalArgumentException.class, () -> new CitySlug(""));
    }
}
