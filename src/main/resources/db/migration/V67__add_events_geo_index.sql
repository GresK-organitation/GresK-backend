-- Índice para el pre-filtro de bounding box del radar de proximidad
-- (EventGeoQueryRepository): sin este índice, la búsqueda geoespacial hace
-- un seq scan completo de `events` en cada llamada. Parcial a eventos
-- publicados con coordenadas, que es exactamente lo que filtra la query.
CREATE INDEX idx_events_geo_published
    ON events (venue_latitude_snapshot, venue_longitude_snapshot)
    WHERE status = 'PUBLISHED'
      AND venue_latitude_snapshot IS NOT NULL
      AND venue_longitude_snapshot IS NOT NULL;
