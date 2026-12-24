package com.gresk.modules.show.domain.port.out;

import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.api.ShowFinancesView;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lee lo justo de cada producción para sus cuentas. */
public interface ShowFinancesRepository {

    List<ShowFinancesView> findAll(PromoterId promoterId);

    Optional<ShowFinancesView> find(UUID showId, PromoterId promoterId);

    void lock(UUID showId, PromoterId promoterId);

    /** Los costes de su simulador, con el total de los que van por asistente. */
    List<PlannedCostView> findPlannedCosts(UUID showId, PromoterId promoterId);
}
