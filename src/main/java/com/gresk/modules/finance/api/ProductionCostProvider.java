package com.gresk.modules.finance.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Los costes reales de una producción, para el resultado y las liquidaciones. Lo implementa {@code expense}, que lleva el
 * registro de gastos: así {@code finance} no depende de {@code expense}, que ya depende de él.
 */
public interface ProductionCostProvider {

    /** Las de la producción que vende ese evento. Vacío si no tiene ninguna, o si sigue abierta y aún no hay gastos apuntados. */
    Optional<ProductionAccounts> findAccounts(UUID eventId, UUID promoterId);
}
