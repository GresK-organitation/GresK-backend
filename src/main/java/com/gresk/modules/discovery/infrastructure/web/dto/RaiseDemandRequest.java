package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.demand.DemandSource;

/** {@code source} es opcional — si se omite, se asume {@link DemandSource#ARTIST_PROFILE}. */
public record RaiseDemandRequest(DemandSource source) {
}
