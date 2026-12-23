package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.EventQuote;

import java.util.UUID;

/** Cotiza un concierto con el último rider listo de su cabeza de cartel y el proveedor más barato de cada categoría. */
public interface GenerateEventQuoteUseCase {

    /**
     * @throws com.gresk.shared.domain.exception.NotFoundException                              si el concierto no existe o es de otra promotora
     * @throws com.gresk.modules.quotation.domain.exception.EventHasNoArtistException        si no tiene artista
     * @throws com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException si ya está cotizado
     */
    EventQuote execute(UUID eventId, UUID promoterId, String currency);
}
