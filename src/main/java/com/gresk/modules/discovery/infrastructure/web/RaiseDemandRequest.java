package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;

/** {@code source} es opcional — si se omite, se asume {@link DemandSource#ARTIST_PROFILE}. */
public record RaiseDemandRequest(DemandSource source) {
}
