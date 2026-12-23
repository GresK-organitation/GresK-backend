package com.gresk.modules.discovery.infrastructure.persistence.repository;

/** Proyección nativa de una fila agregada del heatmap de demanda por ciudad. */
public interface CityDemandRow {
    String getCitySlug();
    String getDisplayName();
    String getCountryCode();
    Double getLatitude();
    Double getLongitude();
    Long getActiveCount();
    Long getRecentCount();
}
