package com.gresk.modules.journal.api;

import java.util.UUID;

/** Lo que otros módulos necesitan del diario de los fans. */
public interface JournalApi {

    /**
     * Si una persona puede ver una entrada: siempre las suyas; las de otra, si son públicas, no se han retirado y su cuenta no
     * es privada o la sigue. {@code false} si no existe.
     */
    boolean isVisibleTo(UUID entryId, UUID viewerId);
}
