package com.gresk.modules.account.api.event;

import java.util.Set;
import java.util.UUID;

/** Se ha registrado un fan. El módulo {@code user} crea su perfil en la misma transacción. */
public record UserRegisteredEvent(
        UUID accountId,
        String email,
        String name,
        String description,
        String city,
        Set<String> musicGenres,
        String avatarAssetId
) {}
