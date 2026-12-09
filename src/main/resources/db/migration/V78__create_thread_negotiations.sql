-- ─────────────────────────────────────────────────────────────────────────
-- V78: estado de la negociación de un hilo de emails (fase 4).
--
-- Una fila por hilo de Gmail y promotora. La IA la mantiene al día con cada mensaje nuevo:
--   · summary      → resumen en lenguaje natural de dónde está la conversación
--   · terms        → condiciones vigentes (caché, alquiler de sala, fecha…): [{key,label,value,status,proposedBy,sourceEmailId,updatedAt}]
--   · changes      → historial de cambios detectados: [{termKey,label,from,to,emailId,at,note}]
--   · open_points  → lo que queda por cerrar: ["…"]
-- La producción del hilo no se guarda aquí: se obtiene de los emails del hilo (email_messages.show_id).
-- ─────────────────────────────────────────────────────────────────────────
CREATE TABLE thread_negotiations (
    id                 UUID          NOT NULL,
    promoter_id        UUID          NOT NULL,
    thread_id_external VARCHAR(500)  NOT NULL,
    subject            VARCHAR(500),

    summary            TEXT          NOT NULL,
    status             VARCHAR(20)   NOT NULL,
    terms              JSONB         NOT NULL DEFAULT '[]'::jsonb,
    changes            JSONB         NOT NULL DEFAULT '[]'::jsonb,
    open_points        JSONB         NOT NULL DEFAULT '[]'::jsonb,

    message_count      INTEGER       NOT NULL DEFAULT 0,
    last_email_id      UUID,
    last_email_at      TIMESTAMPTZ,

    created_at         TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_thread_negotiations PRIMARY KEY (id),
    CONSTRAINT uq_negotiation_thread  UNIQUE (promoter_id, thread_id_external),
    CONSTRAINT fk_negotiation_promoter FOREIGN KEY (promoter_id)   REFERENCES users(id),
    CONSTRAINT fk_negotiation_last_email FOREIGN KEY (last_email_id) REFERENCES email_messages(id) ON DELETE SET NULL,
    CONSTRAINT chk_negotiation_status CHECK (status IN ('OPEN', 'AGREED', 'STALLED', 'UNKNOWN'))
);
