-- "El Descenso" (Explora): artistas descubiertos por cada usuario. El tier se congela en el
-- primer descubrimiento para poder otorgar el sello "Lo viste antes" (ver EARLY_DISCOVERER).

CREATE TABLE user_artist_discovery (
    id                       UUID PRIMARY KEY,
    user_id                  UUID NOT NULL,
    artist_id                UUID NOT NULL,
    size_tier_at_discovery   VARCHAR(20) NOT NULL,
    discovered_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_artist_discovery UNIQUE (user_id, artist_id)
);

CREATE INDEX idx_user_artist_discovery_user ON user_artist_discovery (user_id, discovered_at DESC);
CREATE INDEX idx_user_artist_discovery_artist ON user_artist_discovery (artist_id);

CREATE TABLE user_artist_discovery_sources (
    discovery_id UUID NOT NULL REFERENCES user_artist_discovery (id) ON DELETE CASCADE,
    source       VARCHAR(20) NOT NULL,
    PRIMARY KEY (discovery_id, source),
    CONSTRAINT chk_discovery_source CHECK (source IN ('SAVE', 'WANT', 'LISTEN', 'FICHA'))
);

ALTER TABLE cultural_badges DROP CONSTRAINT chk_badge_type;
ALTER TABLE cultural_badges ADD CONSTRAINT chk_badge_type
    CHECK (badge_type IN ('FIRST_CONCERT', 'LOCAL_GUARDIAN', 'NOMAD', 'EARLY_DISCOVERER'));
