-- La vida del fan: seguidos, pasaporte, diario, listas, lo que ha descubierto y lo que ha pedido para su ciudad.

INSERT INTO user_privacy_settings (user_id, is_private) SELECT id, FALSE FROM users;
INSERT INTO user_follows (follower_id, followee_id, followed_at)
SELECT pg_temp.id(1, a), pg_temp.id(1, b), pg_temp.dia(-200 + 10 * b) FROM generate_series(1, 13) a, generate_series(1, 13) b
 WHERE a <> b AND (a = 1 OR b = 1 OR pg_temp.azar('sigue' || a || '-' || b) < 0.4);
INSERT INTO user_follows (follower_id, followee_id, followed_at) SELECT pg_temp.id(1, n), pg_temp.id(1, 1), pg_temp.dia(-n) FROM generate_series(14, 47) n;

-- Un sello por concierto al que se entró. Con 8, Júlia es nivel Oro
INSERT INTO passport_stamps (id, user_id, ticket_id, event_id, venue_id, venue_capacity_snapshot, poster_asset_id, event_title, venue_name, venue_city, event_date, issued_at)
SELECT pg_temp.id(30, k.concierto * 10000 + k.persona), pg_temp.id(1, k.persona), k.entrada, pg_temp.id(20, k.concierto), pg_temp.id(4, c.sala), c.plazas,
       'events/covers/concert' || c.foto, c.titulo, c.sala_nombre, 'Barcelona', c.cuando, c.cuando
  FROM compras k JOIN cartel c ON c.n = k.concierto WHERE k.usada;
INSERT INTO digital_passports (user_id, current_level, created_at)
SELECT user_id, CASE WHEN count(*) >= 15 THEN 'PLATINUM' WHEN count(*) >= 8 THEN 'GOLD' WHEN count(*) >= 3 THEN 'SILVER' ELSE 'BRONZE' END, min(issued_at)
  FROM passport_stamps GROUP BY user_id;
INSERT INTO cultural_badges (id, user_id, badge_type, earned_at, criteria_snapshot) VALUES
    (pg_temp.id(31, 1), pg_temp.id(1, 1), 'FIRST_CONCERT', pg_temp.dia(pg_temp.faltan(-11, 5), '21:30'), 'Rey Bakú · Escolta'),
    (pg_temp.id(31, 2), pg_temp.id(1, 1), 'LOCAL_GUARDIAN', pg_temp.dia(pg_temp.faltan(-4, 5), '23:50'), 'Tres conciertos en salas pequeñas');

INSERT INTO user_music_dna (id, user_id, intensidad_score, intensidad_label, diversidad_score, diversidad_label, criticidad_score, criticidad_label,
                            localismo_score, localismo_label, antiguedad_score, antiguedad_label, autenticidad_score, autenticidad_label, summary_phrase,
                            calculated_at, data_sufficiency) VALUES
    (pg_temp.id(32, 1), pg_temp.id(1, 1), 5.90, 'Asiduo', 8.40, 'Ecléctico', 7.20, 'Crítico', 9.60, 'Arraigado', 8.80, 'Archivo vivo', 9.40, 'Irrefutable',
     'Arraigado · Irrefutable · Archivo vivo', pg_temp.dia(-1, '04:00'), 'ESTABLISHED');

-- Diario: conciertos de antes de GresK
INSERT INTO journal_entries (id, user_id, artist_name, approx_date, date_precision, venue_name, city, notes, genre, visibility, created_at, updated_at)
SELECT pg_temp.id(33, n), pg_temp.id(1, persona), artista, fecha::date, precision_fecha, sala, 'Barcelona', nota, genero, 'PUBLIC', pg_temp.dia(-hace, '12:00'), pg_temp.dia(-hace, '12:00')
  FROM (VALUES
    (1, 1, 'Vera Llum', '2019-11-15', 'MONTH', 'Heliogàbal', 'La primera vez que las vi. Éramos treinta y aún no tenían batería.', 'INDIE', 2),
    (2, 1, 'Quartet Montjuïc', '2022-03-04', 'EXACT_DATE', 'Harlem Jazz Club', 'Entré por la lluvia y me quedé los dos pases.', 'JAZZ', 6),
    (3, 1, 'Òrbita 909', '2023-06-01', 'MONTH', 'La Nau', 'Mi primer directo de máquinas. No entendí nada y me encantó.', 'TECHNO', 11),
    (4, 2, 'Los Relevos', '2021-10-01', 'MONTH', 'Sala Apolo', 'Gira del tercer disco. Mi padre se vino y acabó cantando.', 'ROCK', 3),
    (5, 4, 'KRÜMA', '2024-02-10', 'EXACT_DATE', 'Razzmatazz', 'Primera vez en Barcelona. Salimos de día.', 'TECHNO', 1),
    (6, 6, 'Ánima Rota', '2020-02-01', 'MONTH', 'Sala Apolo', 'El último concierto antes de que cerrara todo.', 'PUNK', 5)
  ) d(n, persona, artista, fecha, precision_fecha, sala, nota, genero, hace);
INSERT INTO journal_entry_media (id, entry_id, media_type, asset_id, display_order, created_at)
SELECT pg_temp.id(34, n), pg_temp.id(33, n), 'PHOTO', 'events/covers/concert' || 1 + n % 5, 0, pg_temp.dia(-1) FROM generate_series(1, 6) n;

INSERT INTO curated_lists (id, owner_id, title, description, visibility, created_at, updated_at) VALUES
    (pg_temp.id(35, 1), pg_temp.id(1, 1), 'Salas de menos de 200', 'Los mejores conciertos son los que caben en un comedor grande.', 'PUBLIC', pg_temp.dia(-30), pg_temp.dia(-5)),
    (pg_temp.id(35, 2), pg_temp.id(1, 9004), 'Para entender Barcelona en directo', 'Cinco noches que explican la ciudad.', 'PUBLIC', pg_temp.dia(-40), pg_temp.dia(-8));
INSERT INTO curated_list_items (id, list_id, entry_type, entry_id, position, added_at) VALUES
    (pg_temp.id(36, 1), pg_temp.id(35, 1), 'VERIFIED_REVIEW', pg_temp.id(22, 80002), 0, pg_temp.dia(-20)),
    (pg_temp.id(36, 2), pg_temp.id(35, 1), 'VERIFIED_REVIEW', pg_temp.id(22, 30002), 1, pg_temp.dia(-10)),
    (pg_temp.id(36, 3), pg_temp.id(35, 1), 'JOURNAL_ENTRY', pg_temp.id(33, 1), 2, pg_temp.dia(-2)),
    (pg_temp.id(36, 4), pg_temp.id(35, 2), 'VERIFIED_REVIEW', pg_temp.id(22, 50002), 0, pg_temp.dia(-12)),
    (pg_temp.id(36, 5), pg_temp.id(35, 2), 'JOURNAL_ENTRY', pg_temp.id(33, 5), 1, pg_temp.dia(-1));
INSERT INTO list_followers (list_id, user_id, followed_at) SELECT pg_temp.id(35, 1), pg_temp.id(1, n), pg_temp.dia(-n) FROM generate_series(2, 9) n;
INSERT INTO list_followers (list_id, user_id, followed_at) SELECT pg_temp.id(35, 2), pg_temp.id(1, n), pg_temp.dia(-n) FROM generate_series(1, 26) n;

-- Un creador verificado
INSERT INTO tastemaker_profiles (id, account_id, type, display_name, bio, status, verified_at, created_at, updated_at) VALUES
    (pg_temp.id(37, 1), pg_temp.id(1, 9004), 'JOURNALIST', 'Jordi Casamitjana', 'Cuaderno de Sala: lo que pasa cada semana en las salas de Barcelona.', 'VERIFIED',
     pg_temp.dia(-250), pg_temp.dia(-260), pg_temp.dia(-250));
INSERT INTO tastemaker_followers (tastemaker_id, user_id, followed_at) SELECT pg_temp.id(37, 1), pg_temp.id(1, n), pg_temp.dia(-n % 200) FROM generate_series(1, 184) n;
INSERT INTO recommendations (id, tastemaker_id, target_type, target_id, note, status, published_at, created_at, updated_at) VALUES
    (pg_temp.id(38, 1), pg_temp.id(37, 1), 'EVENT', pg_temp.id(20, 11), 'La he visto dos veces este año y ninguna se pareció a la otra. Llega pronto: en Paral·lel 62 se oye mejor delante.', 'PUBLISHED',
     pg_temp.dia(-2, '09:00'), pg_temp.dia(-2, '09:00'), pg_temp.dia(-2, '09:00')),
    (pg_temp.id(38, 2), pg_temp.id(37, 1), 'ARTIST', pg_temp.id(6, 11), 'Dos minutos por canción y ninguna sobra.', 'PUBLISHED', pg_temp.dia(-5, '09:00'), pg_temp.dia(-5, '09:00'), pg_temp.dia(-5, '09:00'));

INSERT INTO setlists (id, event_id, status, created_at, updated_at) VALUES (pg_temp.id(39, 1), pg_temp.id(20, 1), 'CONFIRMED', pg_temp.dia(-30), pg_temp.dia(-28));
INSERT INTO setlist_songs (id, setlist_id, artist, track, proposed_by, position)
SELECT pg_temp.id(40, n), pg_temp.id(39, 1), 'Vera Llum', cancion, pg_temp.id(1, 1 + n % 5), n - 1
  FROM unnest(ARRAY['Hivern a Begur', 'Costa Brava', 'Tramuntana', 'Els banyistes', 'Cala tancada', 'Fora de temporada', 'Últim tren a Flaçà']) WITH ORDINALITY s(cancion, n);
INSERT INTO setlist_song_upvotes (song_id, user_id) SELECT pg_temp.id(40, s), pg_temp.id(1, p) FROM generate_series(1, 7) s, generate_series(1, 30) p WHERE pg_temp.azar('voto' || s || '-' || p) < 0.5;

-- ── Explora y «Bring Them» ──────────────────────────────────────────────────
INSERT INTO artist_discovery_profile (id, artist_id, size_tier, spotify_popularity, gresk_review_count, gresk_verified_attendees, known_by_count, gresk_score,
                                      has_upcoming_events, next_event_date, next_event_city, first_discovered_at, calculated_at)
SELECT pg_temp.id(41, n), pg_temp.id(6, n), CASE WHEN n IN (7, 10) THEN 'GROWING' WHEN n IN (1, 2, 5, 6) THEN 'EMERGING' WHEN n IN (4, 12) THEN 'MICRO' ELSE 'SMALL' END,
       34 + n, m.resenas, m.resenas, m.resenas + 20 * n, 4.5 + 0.4 * n, prox.fecha IS NOT NULL, prox.fecha, CASE WHEN prox.fecha IS NOT NULL THEN 'Barcelona' END,
       pg_temp.dia(-200), pg_temp.dia(-1)
  FROM generate_series(1, 12) n
  CROSS JOIN LATERAL (SELECT count(DISTINCT r.user_id)::int AS resenas FROM reviews r JOIN event_artists ea ON ea.event_id = r.event_id WHERE ea.artist_id = pg_temp.id(6, n)) m
  CROSS JOIN LATERAL (SELECT min(e.event_date)::date AS fecha FROM events e JOIN event_artists ea ON ea.event_id = e.id
                       WHERE ea.artist_id = pg_temp.id(6, n) AND e.status IN ('PUBLISHED', 'SOLD_OUT') AND e.event_date > now()) prox;

INSERT INTO user_artist_discovery (id, user_id, artist_id, size_tier_at_discovery, discovered_at)
SELECT pg_temp.id(42, n), pg_temp.id(1, 1), pg_temp.id(6, artista), nivel, pg_temp.dia(-hace) FROM (VALUES
    (1, 8, 'MICRO', 120), (2, 11, 'MICRO', 90), (3, 6, 'EMERGING', 12), (4, 9, 'SMALL', 4)) d(n, artista, nivel, hace);
INSERT INTO user_artist_discovery_sources (discovery_id, source) VALUES
    (pg_temp.id(42, 1), 'LISTEN'), (pg_temp.id(42, 2), 'SAVE'), (pg_temp.id(42, 3), 'SAVE'), (pg_temp.id(42, 4), 'LISTEN');

INSERT INTO artist_demand_signals (id, artist_id, user_id, city, city_slug, country_code, latitude, longitude, geo_city_id, source, first_raised_at, raised_at, created_at)
SELECT pg_temp.id(43, d.artista * 10000 + p.n), pg_temp.id(6, d.artista), pg_temp.id(1, p.n), g.display_name, g.slug, 'ES', g.latitude, g.longitude, g.id,
       pg_temp.elegir(ARRAY['ARTIST_PROFILE', 'ARTIST_PROFILE', 'DISCOVERY_LIST', 'HEATMAP', 'SHARED_LINK'], 'via' || d.artista || p.n), t.momento, t.momento, t.momento
  FROM (VALUES (2, 'barcelona', 1, 190), (2, 'valencia', 191, 240), (2, 'bilbao', 241, 275), (1, 'madrid', 100, 220), (1, 'valencia', 221, 270), (1, 'barcelona', 300, 380),
               (3, 'barcelona', 50, 130), (3, 'madrid', 131, 170), (5, 'barcelona', 200, 330), (6, 'barcelona', 400, 520), (6, 'sevilla', 521, 600),
               (10, 'madrid', 600, 760), (10, 'barcelona', 761, 900), (7, 'madrid', 900, 990), (11, 'barcelona', 1, 60)) d(artista, ciudad, desde, hasta)
  JOIN geo_cities g ON g.slug = d.ciudad
  CROSS JOIN LATERAL generate_series(d.desde, d.hasta) p(n)
  CROSS JOIN LATERAL (SELECT pg_temp.dia(-1 - (110 * pg_temp.azar('pide' || d.artista || '-' || p.n))::int, '19:00') AS momento) t;

-- Los hitos de votos, con la fecha del voto que los alcanzó: el panel avisa de los del último mes.
INSERT INTO artist_city_demand_thresholds (id, artist_id, city_slug, threshold, active_count_at_crossing, reached_at)
SELECT gen_random_uuid(), v.artist_id, v.city_slug, v.orden, v.orden, v.first_raised_at
  FROM (SELECT artist_id, city_slug, first_raised_at, row_number() OVER (PARTITION BY artist_id, city_slug ORDER BY first_raised_at, id) AS orden
          FROM artist_demand_signals) v
 WHERE v.orden IN (25, 50, 100, 250);
