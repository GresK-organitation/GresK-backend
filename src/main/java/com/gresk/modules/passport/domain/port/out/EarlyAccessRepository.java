package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.EarlyAccessRedemption;

import java.util.Optional;
import java.util.UUID;

/** El acceso anticipado de cada evento y quién lo ha canjeado. */
public interface EarlyAccessRepository {

    void save(EarlyAccessConfig config);

    Optional<EarlyAccessConfig> findConfig(UUID eventId);

    /** Hasta que acabe la transacción, los demás canjes de ese evento esperan: así el cupo no se pasa. */
    Optional<EarlyAccessConfig> lockConfig(UUID eventId);

    boolean hasRedeemed(UUID userId, UUID eventId);

    long countRedemptions(UUID eventId);

    /** @return {@code false} si esa persona ya lo había canjeado */
    boolean saveIfAbsent(EarlyAccessRedemption redemption);
}
