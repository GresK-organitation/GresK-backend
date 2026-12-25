package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.port.in.GetSuggestedRatingCriteriaUseCase;
import com.gresk.shared.domain.MusicGenre;
import org.springframework.stereotype.Service;

import java.util.List;

/** Las sugerencias son fijas y no se guardan: solo rellenan el formulario. */
@Service
public class GetSuggestedRatingCriteriaService implements GetSuggestedRatingCriteriaUseCase {

    private static final List<String> GENERAL = List.of("Sonido", "Ambiente", "Artista", "Recinto");
    private static final List<String> LIVE_BAND = List.of("Energía en directo", "Sonido", "Setlist", "Ambiente");

    @Override
    public List<String> execute(MusicGenre genre) {
        if (genre == null) return GENERAL;
        return switch (genre) {
            case JAZZ, LATIN_JAZZ -> List.of("Improvisación", "Sonido", "Interacción con el público", "Ambiente");
            case TECHNO, HOUSE, ELECTRONIC -> List.of("Luces", "Selección musical", "Sonido", "Energía de la pista");
            case ROCK, METAL, PUNK -> LIVE_BAND;
            case HIP_HOP, TRAP -> List.of("Flow", "Sonido", "Interacción con el público", "Ambiente");
            case CLASSICAL -> List.of("Acústica de la sala", "Interpretación", "Ambiente");
            case FLAMENCO -> List.of("Duende", "Interpretación", "Ambiente");
            case R_AND_B -> List.of("Voz en directo", "Sonido", "Ambiente");
            case REGGAETON -> List.of("Energía de la pista", "Sonido", "Interacción con el público");
            case POP -> List.of("Puesta en escena", "Sonido", "Setlist", "Ambiente");
            case INDIE -> List.of("Sonido", "Setlist", "Ambiente");
            default -> GENERAL;
        };
    }
}
