package com.gresk.modules.promoter.api;

import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan de una promotora. */
public interface PromoterApi {

    /** Vacío si no existe o si la cuenta no es de una promotora. */
    Optional<PromoterView> find(UUID promoterId);

    boolean exists(UUID promoterId);

    /**
     * Exige que la cuenta esté aprobada y sin bloquear.
     *
     * @throws com.gresk.shared.domain.exception.ForbiddenException {@code PROMOTER_NOT_ACTIVE} si no lo está
     */
    void requireActive(UUID promoterId);
}
