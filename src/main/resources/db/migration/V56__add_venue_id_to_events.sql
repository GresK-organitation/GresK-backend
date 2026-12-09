-- ─────────────────────────────────────────────────────────────────────────
-- V56: events se conecta al catálogo global de recintos. Sin FK física hacia
-- venues (mismo patrón que shows.venue_id: referencia lógica, no acopla el
-- ciclo de vida de events al de venues). Nullable: los eventos históricos no
-- tienen forma fiable de resolverse automáticamente contra el catálogo.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE events ADD COLUMN venue_id UUID;
CREATE INDEX idx_events_venue_id ON events (venue_id);
