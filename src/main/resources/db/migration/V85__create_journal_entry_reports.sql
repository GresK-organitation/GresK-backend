-- Reportes de entradas públicas del diario (se ven en las historias de Inicio).
-- Una entrada reportada deja de verse para quien la reporta; si un administrador la retira
-- (status REMOVED) deja de verse para todos salvo su autor.
CREATE TABLE journal_entry_reports (
    id           UUID        NOT NULL,
    entry_id     UUID        NOT NULL,
    reporter_id  UUID        NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at   TIMESTAMPTZ NOT NULL,
    resolved_at  TIMESTAMPTZ,
    resolved_by  UUID,

    CONSTRAINT pk_journal_entry_reports      PRIMARY KEY (id),
    CONSTRAINT fk_journal_reports_entry      FOREIGN KEY (entry_id)    REFERENCES journal_entries (id) ON DELETE CASCADE,
    CONSTRAINT fk_journal_reports_reporter   FOREIGN KEY (reporter_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_journal_report_per_user    UNIQUE (entry_id, reporter_id),
    CONSTRAINT chk_journal_report_status     CHECK (status IN ('PENDING', 'REMOVED', 'DISMISSED'))
);

CREATE INDEX idx_journal_reports_status ON journal_entry_reports (status);
