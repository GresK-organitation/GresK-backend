package com.gresk.modules.promoter.domain.port.out;

import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

/** Los perfiles de promotora. {@code save} crea o actualiza. */
public interface PromoterRepository {

    Optional<Promoter> findById(PromoterId id);

    boolean existsById(PromoterId id);

    void save(Promoter promoter);
}
