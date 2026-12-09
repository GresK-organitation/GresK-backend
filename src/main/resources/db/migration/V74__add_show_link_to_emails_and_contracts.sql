-- ─────────────────────────────────────────────────────────────────────────
-- V74: la producción (show) como eje de emails y contratos.
--
-- Hasta ahora emails y contratos se vinculaban solo al Event (ficha pública), que no existe
-- hasta guardar la ficha, así que una producción en BORRADOR / OPCION_HOLD no podía tener
-- contratos ni correos. Se añade:
--   · show_id     → producción a la que pertenece (nulable, FK con SET NULL)
--   · link_status → UNASSIGNED (pendiente de asignar) | LINKED (vinculado) | GENERAL
--                   (no pertenece a ninguna producción; sale de la cola de pendientes)
--
-- Los vínculos antiguos al evento se conservan; el backfill solo rellena show_id donde el
-- evento ya está ligado a un show de la misma promotora (vínculo explícito, sin heurísticas).
-- Todo lo demás queda UNASSIGNED para revisarlo en la cola "Sin asignar".
--
-- Bookings, tareas de agenda y checklists de rider quedan fuera: los bookings nunca se
-- vincularon a un evento desde la aplicación, las tareas usan linked_entity_* y el checklist
-- de rider ya cuelga de event_id (la producción se obtiene por shows.linked_marketplace_event_id).
-- ─────────────────────────────────────────────────────────────────────────

-- ── email_messages ────────────────────────────────────────────────────────
ALTER TABLE email_messages ADD COLUMN show_id     UUID;
ALTER TABLE email_messages ADD COLUMN link_status VARCHAR(12) NOT NULL DEFAULT 'UNASSIGNED';

ALTER TABLE email_messages ADD CONSTRAINT fk_email_show
    FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE SET NULL;
ALTER TABLE email_messages ADD CONSTRAINT chk_email_link_status
    CHECK (link_status IN ('UNASSIGNED', 'LINKED', 'GENERAL'));

UPDATE email_messages m
   SET show_id = s.id
  FROM shows s
 WHERE m.event_id IS NOT NULL
   AND s.linked_marketplace_event_id = m.event_id
   AND s.promoter_id = m.promoter_id;

UPDATE email_messages
   SET link_status = 'LINKED'
 WHERE event_id IS NOT NULL OR show_id IS NOT NULL;

CREATE INDEX idx_email_show ON email_messages (show_id, received_at DESC) WHERE show_id IS NOT NULL;
CREATE INDEX idx_email_unassigned ON email_messages (promoter_id, received_at DESC) WHERE link_status = 'UNASSIGNED';

-- ── contracts ─────────────────────────────────────────────────────────────
ALTER TABLE contracts ADD COLUMN show_id     UUID;
ALTER TABLE contracts ADD COLUMN link_status VARCHAR(12) NOT NULL DEFAULT 'UNASSIGNED';

ALTER TABLE contracts ADD CONSTRAINT fk_contracts_show
    FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE SET NULL;
ALTER TABLE contracts ADD CONSTRAINT chk_contracts_link_status
    CHECK (link_status IN ('UNASSIGNED', 'LINKED', 'GENERAL'));

UPDATE contracts c
   SET show_id = s.id
  FROM shows s
 WHERE c.linked_event_id IS NOT NULL
   AND s.linked_marketplace_event_id = c.linked_event_id
   AND s.promoter_id = c.promoter_id;

UPDATE contracts
   SET link_status = 'LINKED'
 WHERE linked_event_id IS NOT NULL OR show_id IS NOT NULL;

CREATE INDEX idx_contracts_show ON contracts (show_id) WHERE show_id IS NOT NULL;
CREATE INDEX idx_contracts_unassigned ON contracts (promoter_id) WHERE link_status = 'UNASSIGNED';
