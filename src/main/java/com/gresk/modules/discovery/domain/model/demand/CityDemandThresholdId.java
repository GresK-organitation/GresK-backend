package com.gresk.modules.discovery.domain.model.demand;

import java.util.UUID;

public record CityDemandThresholdId(UUID value) {

    public CityDemandThresholdId {
        if (value == null) throw new IllegalArgumentException("CityDemandThresholdId must not be null");
    }

    public static CityDemandThresholdId generate() { return new CityDemandThresholdId(UUID.randomUUID()); }

    public static CityDemandThresholdId of(UUID value) { return new CityDemandThresholdId(value); }

    @Override
    public String toString() { return value.toString(); }
}
