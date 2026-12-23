package com.gresk.modules.discovery.infrastructure.web.dto;

/** Resumen público de demanda de un artista — sin campos por usuario (ver {@code /me}). */
public record DemandSummaryResponse(String artistId, long totalActive) {
}
