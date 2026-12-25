package com.gresk.modules.artist.application.port.in.metrics;

/** Guarda la tracción de hoy en Bandsintown de todos los artistas. Se puede repetir: no mide dos veces el mismo día. */
public interface CollectArtistTractionUseCase {

    void execute();
}
