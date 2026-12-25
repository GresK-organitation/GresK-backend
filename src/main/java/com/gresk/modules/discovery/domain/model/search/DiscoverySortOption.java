package com.gresk.modules.discovery.domain.model.search;

public enum DiscoverySortOption {
    GRESK_SCORE,
    SMALLEST,
    MOST_RECENT,
    /** Modo "Antes que nadie": fecha de alta en el catálogo GresK, ascendente. */
    EARLIEST_DISCOVERY,
    /** Orden de Explora: primero quien tiene concierto, luego los recién llegados y rotación diaria. */
    FEED
}
