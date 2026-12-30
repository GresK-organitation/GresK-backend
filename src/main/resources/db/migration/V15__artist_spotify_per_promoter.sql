-- Dos promotoras pueden trabajar con el mismo grupo: cada una tiene su ficha y todas pueden vincular su perfil de Spotify.
-- Una misma promotora sigue sin poder tenerlo dos veces.
ALTER TABLE artists DROP CONSTRAINT uq_artists_spotify_artist;
ALTER TABLE artists ADD CONSTRAINT uq_artists_promoter_spotify_artist UNIQUE (promoter_id, spotify_artist_id);
