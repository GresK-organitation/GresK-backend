-- Módulo `social`: grafo de follow entre usuarios, con cuentas privadas y
-- solicitudes de follow pendientes de aprobación.
--
-- - user_privacy_settings: ausencia de fila = cuenta pública (evita sembrar
--   una fila por cada usuario existente).
-- - follow_requests: ciclo de vida PENDING/ACCEPTED/REJECTED por par
--   (requester, target); se reactiva en vez de duplicarse (idioma igual al
--   de artist_demand_signals en el módulo discovery).
-- - user_follows: única fuente de verdad para relaciones ya aceptadas
--   (contadores, listas de followers/following, futuro feed).

CREATE TABLE user_privacy_settings (
    user_id     UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    is_private  BOOLEAN NOT NULL DEFAULT false,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE follow_requests (
    id            UUID PRIMARY KEY,
    requester_id  UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status        VARCHAR(20) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    responded_at  TIMESTAMPTZ,
    CONSTRAINT uq_follow_request UNIQUE (requester_id, target_id),
    CONSTRAINT chk_follow_request_no_self CHECK (requester_id <> target_id),
    CONSTRAINT chk_follow_request_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED'))
);

CREATE INDEX idx_follow_requests_target_pending ON follow_requests(target_id) WHERE status = 'PENDING';

CREATE TABLE user_follows (
    follower_id  UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    followee_id  UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    followed_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (follower_id, followee_id),
    CONSTRAINT chk_no_self_follow CHECK (follower_id <> followee_id)
);

CREATE INDEX idx_user_follows_followee ON user_follows(followee_id);
