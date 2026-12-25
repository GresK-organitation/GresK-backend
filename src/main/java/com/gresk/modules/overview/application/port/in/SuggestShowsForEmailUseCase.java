package com.gresk.modules.overview.application.port.in;

import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;

import java.util.List;
import java.util.UUID;

/** Propone a qué producción pertenece un correo. Solo propone: asignarlo lo decide la promotora. */
public interface SuggestShowsForEmailUseCase {

    /**
     * Como mucho tres, la más probable primero.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException {@code EMAIL_MESSAGE_NOT_FOUND} si no existe o es de otra promotora
     */
    List<Suggestion> execute(UUID emailId, UUID promoterId);
}
