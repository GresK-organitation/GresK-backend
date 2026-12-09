-- Caducidad y visitas de los enlaces públicos de contratos y riders. El token sigue en cada
-- documento; sin fila aquí, el enlace no caduca (así siguen funcionando los ya repartidos).
CREATE TABLE share_links (
    token           VARCHAR(36) NOT NULL,
    expires_at      TIMESTAMPTZ,
    first_viewed_at TIMESTAMPTZ,
    last_viewed_at  TIMESTAMPTZ,
    view_count      INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT pk_share_links PRIMARY KEY (token)
);
