package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.Stamp;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Los sellos de los pasaportes. */
public interface StampRepository {

    /** @return {@code false} si esa entrada ya tenía sello */
    boolean saveIfAbsent(Stamp stamp);

    /** Guarda los cambios de un sello que ya existe. */
    void save(Stamp stamp);

    Optional<Stamp> findById(UUID stampId);

    /** Los activos de una persona, el último primero. */
    List<Stamp> findActive(UUID userId);

    long countActive(UUID userId);

    /** Los activos en salas con ese aforo o menos. */
    long countActiveInVenuesUpTo(UUID userId, int capacity);

    /** En cuántas ciudades distintas. */
    long countActiveCities(UUID userId);
}
