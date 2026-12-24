package com.gresk.modules.contract.api;

import java.util.List;
import java.util.UUID;

/**
 * Los cachés que tiene que pagar una promotora: los de sus contratos de actuación con importe, sin contar los cancelados ni los anulados.
 * El más alto, primero.
 */
public interface PerformanceFeeApi {

    List<PerformanceFeeView> findAll(UUID promoterId);

    /**
     * Los de una producción: los que apuntan a ella y los que solo apuntan a su ficha de venta.
     *
     * @param eventId {@code null} si no tiene ficha
     */
    List<PerformanceFeeView> findByShow(UUID showId, UUID eventId, UUID promoterId);
}
