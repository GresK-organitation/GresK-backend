-- Bloqueo optimista del ADN musical actual. El histórico, las cartas y las veces que se comparten solo se añaden.
ALTER TABLE user_music_dna ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
