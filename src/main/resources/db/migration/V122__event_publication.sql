-- Eventos de dominio que aún no ha terminado de procesar quien los escucha (Spring Modulith, ADR-007).
-- Se guardan en la misma transacción que los publica y se borran al procesarlos.
CREATE TABLE event_publication (
    id               UUID        NOT NULL,
    listener_id      TEXT        NOT NULL,
    event_type       TEXT        NOT NULL,
    serialized_event TEXT        NOT NULL,
    publication_date TIMESTAMPTZ NOT NULL,
    completion_date  TIMESTAMPTZ,

    CONSTRAINT pk_event_publication PRIMARY KEY (id)
);

CREATE INDEX idx_event_publication_serialized_event ON event_publication USING hash (serialized_event);
CREATE INDEX idx_event_publication_completion_date  ON event_publication (completion_date);
