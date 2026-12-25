package com.gresk.modules.social.api;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lo que otros módulos necesitan de las relaciones entre fans. */
public interface SocialApi {

    /** A quién sigue una persona, sin contar las solicitudes pendientes. Los últimos seguidos primero. */
    List<UUID> findFollowing(UUID userId, int limit);

    /**
     * Si una persona puede ver la actividad de otra (su diario, sus listas...): siempre la suya y la de las cuentas públicas;
     * la de una cuenta privada, solo si la sigue.
     */
    boolean canSeeActivityOf(UUID viewerId, UUID ownerId);

    /** De esas personas, cuáles no dejan ver su actividad a quien mira: tienen la cuenta privada y no las sigue. */
    Set<UUID> findHiddenFrom(UUID viewerId, Collection<UUID> ownerIds);
}
