package com.gresk.modules.overview.application.port.in;

import com.gresk.modules.overview.domain.model.SearchResults;

import java.util.UUID;

/** Busca entre las producciones, artistas, contratos y correos de una promotora. */
public interface SearchPromoterDataUseCase {

    /** Hasta 5 de cada. Con menos de 2 letras no busca. */
    SearchResults execute(UUID promoterId, String text);
}
