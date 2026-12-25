package com.gresk.modules.artist.application.port.in.metrics;

/** Guarda las métricas de hoy de los artistas vinculados a Spotify. Se puede repetir: no mide dos veces el mismo día. */
public interface CollectArtistMetricsUseCase {

    void execute();
}
