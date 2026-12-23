package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.demand.DemandSource;
import io.swagger.v3.oas.annotations.media.Schema;

/** @param source {@code null} equivale a {@link DemandSource#ARTIST_PROFILE} */
public record RaiseDemandRequest(@Schema(description = "Desde qué pantalla se vota", example = "ARTIST_PROFILE") DemandSource source) {}
