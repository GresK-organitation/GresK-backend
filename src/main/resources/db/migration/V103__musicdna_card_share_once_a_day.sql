-- Una carta compartida cuenta una vez por canal y día. Las filas anteriores no llevan día (NULL): se conservan y no chocan.
ALTER TABLE music_dna_card_share_event ADD COLUMN shared_on DATE;
ALTER TABLE music_dna_card_share_event ADD CONSTRAINT uq_music_dna_card_share_day UNIQUE (card_id, channel, shared_on);
DROP INDEX idx_music_dna_card_share_event_card_id;   -- lo cubre la restricción nueva
