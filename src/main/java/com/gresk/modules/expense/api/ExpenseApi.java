package com.gresk.modules.expense.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan saber de los gastos de una producción. */
public interface ExpenseApi {

    /** Los gastos de la producción que vende ese evento. Vacío si la promotora no tiene ninguna o aún no hay gastos apuntados. */
    Optional<List<ProductionCostView>> findCosts(UUID eventId, UUID promoterId);
}
