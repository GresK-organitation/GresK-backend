package com.gresk.modules.overview.domain.service;

import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Candidate;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ShowSuggestionScorerTest {

    private final UUID trapId = UUID.randomUUID();
    private final UUID rockId = UUID.randomUUID();

    private final List<Candidate> candidates = List.of(
            new Candidate(trapId, "Trap Capital Live", "Sala Apolo", List.of("Capital Boys")),
            new Candidate(rockId, "Rock en la Rambla", "La Rambla Club", List.of("Los Vientos")));

    @Test
    void mencionarElNombreDelShowYSuArtistaDaConfianzaAlta() {
        var out = ShowSuggestionScorer.suggest("Cambio de recinto para Trap Capital Live",
                "Hola, Capital Boys llegan una hora antes.", "Marina", candidates);

        assertEquals(1, out.size());
        assertEquals(trapId, out.get(0).showId());
        assertEquals("ALTA", out.get(0).confidence());
        assertTrue(out.get(0).score() >= 70);
        assertFalse(out.get(0).reasons().isEmpty());
    }

    @Test
    void ignoraAcentosYMayusculas() {
        var out = ShowSuggestionScorer.suggest("RÓCK EN LA RAMBLA: liquidación", "", null, candidates);

        assertEquals(rockId, out.get(0).showId());
    }

    @Test
    void sinCoincidenciasNoSugiereNada() {
        var out = ShowSuggestionScorer.suggest("Presupuesto??", "¿Podéis enviarme el presupuesto?", "Producción", candidates);

        assertTrue(out.isEmpty());
    }

    @Test
    void soloLaSalaNoAlcanzaElUmbral() {
        var out = ShowSuggestionScorer.suggest("Reserva en Sala Apolo", "", null, candidates);

        assertTrue(out.isEmpty());
    }

    @Test
    void unaPalabraDentroDeOtraNoCuentaComoMencion() {
        var out = ShowSuggestionScorer.suggest("Documentación", "Los Vientosos no vienen", null, candidates);

        assertTrue(out.isEmpty());
    }

    @Test
    void devuelveComoMaximoTresOrdenadasPorPuntuacion() {
        var many = List.of(
                new Candidate(UUID.randomUUID(), "Fiesta Uno", null, List.of()),
                new Candidate(UUID.randomUUID(), "Fiesta Dos", null, List.of()),
                new Candidate(UUID.randomUUID(), "Fiesta Tres", null, List.of()),
                new Candidate(UUID.randomUUID(), "Fiesta Cuatro", null, List.of()));

        var out = ShowSuggestionScorer.suggest("fiesta uno fiesta dos fiesta tres fiesta cuatro", "", null, many);

        assertEquals(3, out.size());
    }

    @Test
    void textoVacioNoSugiereNada() {
        assertTrue(ShowSuggestionScorer.suggest(null, null, null, candidates).isEmpty());
    }

    @Test
    void unShowQueSeLlamaComoSuSalaNoSeSugiereSoloPorElRemitente() {
        var generic = List.of(new Candidate(UUID.randomUUID(), "Apolo", "Apolo", List.of()));

        var out = ShowSuggestionScorer.suggest("Presupuesto??", "¿Podéis enviarme el presupuesto?",
                "Producción Apolo", generic);

        assertTrue(out.isEmpty());
    }

    @Test
    void unSoloIndicioNuncaEsConfianzaAlta() {
        var out = ShowSuggestionScorer.suggest("Rider de Capital Boys", "", null, candidates);

        assertEquals(1, out.size());
        assertEquals("MEDIA", out.get(0).confidence());
    }

    @Test
    void elNombreDelArtistaEnElRemitenteCuenta() {
        var out = ShowSuggestionScorer.suggest("Horarios", "", "Capital Boys Booking", candidates);

        assertEquals(trapId, out.get(0).showId());
    }
}
