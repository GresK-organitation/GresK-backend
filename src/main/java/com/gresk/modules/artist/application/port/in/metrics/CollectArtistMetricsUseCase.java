package com.gresk.modules.artist.application.port.in.metrics;

public interface CollectArtistMetricsUseCase {

    void collectMetrics();

    void purgeOlderThan(int days);
}
