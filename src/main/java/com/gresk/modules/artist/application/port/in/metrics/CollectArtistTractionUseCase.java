package com.gresk.modules.artist.application.port.in.metrics;

/** Invocado por el scheduler; itera todos los artistas con nombre vinculable a Bandsintown. */
public interface CollectArtistTractionUseCase {
    void execute();
    void purgeOlderThan(int retentionDays);
}
