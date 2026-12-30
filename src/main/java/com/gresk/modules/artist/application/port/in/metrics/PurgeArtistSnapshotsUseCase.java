package com.gresk.modules.artist.application.port.in.metrics;

/** Borra las mediciones de Spotify y Bandsintown de hace más de un año. */
public interface PurgeArtistSnapshotsUseCase {

    void execute();
}
