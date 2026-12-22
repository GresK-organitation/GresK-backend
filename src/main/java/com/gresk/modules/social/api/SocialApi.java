package com.gresk.modules.social.api;

import java.util.List;
import java.util.UUID;

/** Lo que otros módulos necesitan de las relaciones entre fans. */
public interface SocialApi {

    /** A quién sigue una persona, sin contar las solicitudes pendientes. */
    List<UUID> findFollowing(UUID userId, int limit);
}
