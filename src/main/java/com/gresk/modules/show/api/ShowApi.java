package com.gresk.modules.show.api;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan de una producción. Siempre acotado a su promotora. */
public interface ShowApi {

    /** Vacío si no existe o es de otra promotora. */
    Optional<ShowView> find(UUID showId, UUID promoterId);

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code SHOW_NOT_FOUND} si no existe o es de otra promotora */
    ShowView get(UUID showId, UUID promoterId);

    /** La producción cuya ficha de venta es este evento; vacío si no la hay o es de otra promotora. */
    Optional<ShowView> findByEvent(UUID eventId, UUID promoterId);

    /**
     * Liquida una producción terminada. Se une a la transacción de quien llama: si falla, no se guarda nada.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException     {@code SHOW_NOT_FOUND} si no existe o es de otra promotora
     * @throws com.gresk.shared.domain.exception.ConflictException     {@code SHOW_ALREADY_SETTLED} si ya lo estaba
     * @throws com.gresk.shared.domain.exception.BusinessRuleException {@code INVALID_SHOW_STATUS_TRANSITION} si no ha terminado
     */
    void settle(UUID showId, UUID promoterId, int attendance, BigDecimal revenue, BigDecimal costs);
}
