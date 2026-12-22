package com.gresk.modules.account.api.event;

import java.util.Set;
import java.util.UUID;

/** Se ha registrado una promotora. El módulo {@code promoter} crea su perfil en la misma transacción. */
public record PromoterRegisteredEvent(
        UUID accountId,
        String email,
        String companyName,
        String description,
        String street,
        String city,
        String country,
        Set<String> musicalGenres,
        String logoAssetId,
        String phone,
        String website
) {}
