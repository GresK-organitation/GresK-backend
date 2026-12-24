package com.gresk.modules.finance.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Los costes reales de una producción, para el resultado y las liquidaciones. Lo implementa {@code expense}, que lleva el
 * registro de gastos: así {@code finance} no depende de {@code expense}, que ya depende de él.
 */
public interface ProductionCostProvider {

    /** Los gastos de la producción que vende ese evento. Vacío si la promotora no tiene ninguna o aún no hay gastos apuntados. */
    Optional<List<ProductionCost>> findCosts(UUID eventId, UUID promoterId);
}
