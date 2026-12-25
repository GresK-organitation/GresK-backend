package com.gresk.modules.rider.api;

import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan de los riders. */
public interface RiderApi {

    /** {@code false} si no existe o es de otra promotora. */
    boolean isOwnedBy(UUID riderId, UUID promoterId);

    /** El último rider listo de un artista, sin contar los archivados; vacío si no tiene o son de otra promotora. */
    Optional<RiderView> findLatestPublished(UUID artistId, UUID promoterId);

    /** Cuánto falta por confirmar del rider de un evento; vacío si no tiene. */
    Optional<ChecklistProgressView> findChecklistProgress(UUID eventId);
}
