package com.gresk.modules.discovery.application.dto;

/** Cómo queda la demanda del artista después de votar. */
public record RaiseDemandSignalResult(long totalActive, long activeInCity, String cityName) {}
