package com.gresk.modules.show.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Las producciones de una promotora, para llevar sus gastos y cerrarlas. */
public interface ShowFinancesApi {

    /** Todas, la fecha más lejana primero y las que no tienen fecha al final. */
    List<ShowFinancesView> findAll(UUID promoterId);

    /** Vacío si no existe o es de otra promotora. */
    Optional<ShowFinancesView> find(UUID showId, UUID promoterId);

    /** Nadie más puede cambiar las cuentas de la producción hasta que acabe la transacción de quien llama. Si no es suya, no hace nada. */
    void lock(UUID showId, UUID promoterId);

    /** Los costes de su simulador; vacío si no lo ha usado. */
    List<PlannedCostView> findPlannedCosts(UUID showId, UUID promoterId);
}
