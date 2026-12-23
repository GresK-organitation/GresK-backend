-- Bloqueo optimista en las tablas del diario que cambian. journal_entry_media solo se añade y se quita: no lo necesita.
ALTER TABLE journal_entries       ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE journal_entry_reports ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Mi diario, por fecha del concierto, y lo último que ha escrito la gente a la que sigo.
CREATE INDEX idx_journal_entries_user_date   ON journal_entries (user_id, approx_date DESC, created_at DESC);
CREATE INDEX idx_journal_entries_user_latest ON journal_entries (user_id, created_at DESC);
DROP INDEX idx_journal_entries_user_id;       -- lo cubren los dos anteriores
DROP INDEX idx_journal_entries_approx_date;   -- nunca se filtra por fecha sin persona

-- Bandeja del administrador.
CREATE INDEX idx_journal_reports_pending ON journal_entry_reports (entry_id, created_at) WHERE status = 'PENDING';
DROP INDEX idx_journal_reports_status;
