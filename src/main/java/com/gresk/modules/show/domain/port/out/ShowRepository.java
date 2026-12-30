package com.gresk.modules.show.domain.port.out;

import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowRepository {

    Show save(Show show);

    Optional<Show> findById(ShowId id);

    /** Vacío si no existe o es de otra promotora. */
    Optional<Show> findByIdAndPromoter(ShowId id, PromoterId promoterId);

    /** La producción que tiene ese evento como ficha de venta; vacío si es de otra promotora. */
    Optional<Show> findByEventAndPromoter(UUID eventId, PromoterId promoterId);

    /**
     * De la más reciente a la más antigua.
     *
     * @param status {@code null} para todas
     */
    PageResult<Show> findByPromoter(PromoterId promoterId, ShowStatus status, PageQuery page);

    /** Las que siguen en opción después de que caducara. */
    List<ShowId> findWithHoldExpired(Instant now);
}
