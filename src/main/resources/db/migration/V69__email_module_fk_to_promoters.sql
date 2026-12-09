-- ─────────────────────────────────────────────────────────────────────────
-- V69: las FK del módulo de email apuntaban a users(id) (V11), pero los
-- promotores viven en promoters/accounts, así que ningún correo, borrador ni
-- token de Gmail de una promotora podía persistirse. Se repuntan a promoters(id).
-- ─────────────────────────────────────────────────────────────────────────
ALTER TABLE email_messages        DROP CONSTRAINT fk_email_promoter;
ALTER TABLE email_draft_replies   DROP CONSTRAINT fk_drafts_promoter;
ALTER TABLE promoter_gmail_tokens DROP CONSTRAINT fk_gmail_tokens_promoter;

ALTER TABLE email_messages        ADD CONSTRAINT fk_email_promoter        FOREIGN KEY (promoter_id) REFERENCES promoters(id);
ALTER TABLE email_draft_replies   ADD CONSTRAINT fk_drafts_promoter       FOREIGN KEY (promoter_id) REFERENCES promoters(id);
ALTER TABLE promoter_gmail_tokens ADD CONSTRAINT fk_gmail_tokens_promoter FOREIGN KEY (promoter_id) REFERENCES promoters(id);
