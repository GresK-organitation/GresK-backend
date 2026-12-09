package com.gresk.modules.venue.domain.model;

import java.util.Objects;
import java.util.UUID;

public record PromoterVenueProfileId(UUID value) {

    public PromoterVenueProfileId {
        Objects.requireNonNull(value, "PromoterVenueProfileId value must not be null");
    }

    public static PromoterVenueProfileId generate() {
        return new PromoterVenueProfileId(UUID.randomUUID());
    }
}
