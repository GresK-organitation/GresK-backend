-- Salas y artistas.
--
-- Las salas existen: nombre, dirección y coordenadas son las reales (OpenStreetMap). Los aforos son aproximados, y los horarios y
-- los datos de carga, orientativos. Los artistas son inventados.

INSERT INTO venues (id, name, address_street, address_city, address_country, latitude, longitude, capacity_configurations, curfew_hard_cutoff,
                    curfew_max_decibels, curfew_restricted_days, curfew_notes, dock_access_height_m, dock_access_width_m, dock_max_vehicle_kg,
                    dock_window_start, dock_window_end, dock_count, dock_notes, verification_status, verified_at, verified_by, created_at)
SELECT pg_temp.id(4, n), nombre, calle, 'Barcelona', 'España', lat, lon, aforos::jsonb, cierre::time, 103, '["SUNDAY"]', nota,
       alto, 2.4, 3500, '10:00', '19:00', 1, carga, 'VERIFIED', pg_temp.dia(-390), 'GresK', pg_temp.dia(-395)
  FROM (VALUES
    (1, 'Sala Apolo', 'Carrer Nou de la Rambla 113', 41.37439, 2.16956,
     '[{"code":"GRAN","label":"Sala grande","layout":"STANDING","maxCapacity":1200},{"code":"LA_2","label":"La [2]","layout":"STANDING","maxCapacity":500}]',
     '06:00', 'Los conciertos acaban antes de las 23:30 si después hay club.', 2.6, 'Carga por la calle lateral. Avisar la víspera.'),
    (2, 'Razzmatazz', 'Carrer dels Almogàvers 122', 41.39758, 2.19124,
     '[{"code":"SALA_1","label":"Sala 1","layout":"STANDING","maxCapacity":2000},{"code":"SALA_2","label":"Sala 2","layout":"STANDING","maxCapacity":800}]',
     '06:00', NULL, 3.8, 'Muelle para furgón y camión pequeño.'),
    (3, 'Paral·lel 62', 'Avinguda del Paral·lel 62', 41.37517, 2.16958,
     '[{"code":"PLATEA","label":"Platea de pie","layout":"STANDING","maxCapacity":900},{"code":"SENTADO","label":"Platea sentada","layout":"SEATED","maxCapacity":420}]',
     '02:00', NULL, 3.0, 'Carga por el Paral·lel antes de las 14:00.'),
    (4, 'La Nau', 'Carrer d''Àlaba 30', 41.39427, 2.19705,
     '[{"code":"SALA","label":"Sala","layout":"STANDING","maxCapacity":450}]', '05:00', NULL, 3.2, 'Puerta a pie de calle.'),
    (5, 'Jamboree', 'Plaça Reial 17', 41.37971, 2.17519,
     '[{"code":"CLUB","label":"Club","layout":"MIXED","maxCapacity":200}]', '05:00', 'Vecinos en la plaza: nada de música fuera.', NULL,
     'Sin acceso rodado a la plaza por la tarde: se carga a mano desde la Rambla.'),
    (6, 'Heliogàbal', 'Carrer de Ramón y Cajal 80', 41.40356, 2.16034,
     '[{"code":"SALA","label":"Sala","layout":"STANDING","maxCapacity":90}]', '23:00', 'Volumen contenido: hay viviendas encima.', NULL, 'Carga a pie de calle.'),
    (7, 'Harlem Jazz Club', 'Carrer de la Comtessa de Sobradiel 8', 41.38112, 2.17842,
     '[{"code":"CLUB","label":"Club","layout":"MIXED","maxCapacity":150}]', '05:00', NULL, NULL, 'Calle peatonal: horario de carga municipal.'),
    (8, 'Luz de Gas', 'Carrer de Muntaner 246', 41.39459, 2.14903,
     '[{"code":"TEATRO","label":"Teatro","layout":"MIXED","maxCapacity":600}]', '05:00', NULL, 2.8, NULL)
  ) s(n, nombre, calle, lat, lon, aforos, cierre, nota, alto, carga);

INSERT INTO promoter_venue_profiles (id, promoter_id, venue_id, contact_name, internal_notes, tags)
SELECT pg_temp.id(5, n), pg_temp.id(1, 9001), pg_temp.id(4, sala), contacto, nota, etiquetas::jsonb
  FROM (VALUES
    (1, 1, 'Coordinación de La [2]', 'Responden rápido. El técnico de sala conoce la mesa mejor que nadie.', '["De confianza","Buen sonido"]'),
    (2, 2, 'Producción', 'Pedir siempre la Sala 1 con dos meses. Barra incluida en el alquiler.', '["Aforo grande"]'),
    (3, 3, 'Programación', 'Buena para presentaciones de disco. La platea sentada funciona con cuerda.', '["Presentaciones","Sentado"]'),
    (4, 5, 'Programación', 'Dos pases por noche. Piano propio, afinado.', '["Jazz","Piano"]')) p(n, sala, contacto, nota, etiquetas);

INSERT INTO artists (id, promoter_id, name, origin, image_asset_id, bio, status, fee, fee_min, fee_max, followers, contact, instagram_url, created_at)
SELECT pg_temp.id(6, n), pg_temp.id(1, 9000 + promotora), nombre, origen, 'events/covers/concert' || foto, bio, estado,
       to_char(minimo, 'FM99G999') || ' – ' || to_char(maximo, 'FM99G999') || ' €', minimo, maximo, seguidores, contacto, NULL, pg_temp.dia(-alta)
  FROM (VALUES
    (1, 1, 'Vera Llum', 'Barcelona, España', 1, 'Canciones de playa en invierno: guitarras limpias, sintetizadores viejos y una voz que no levanta el tono. «Costa Brava» es su segundo disco.',
     'CONFIRMED', 4500, 9000, '48.200', 'booking@veralluum.com', 300),
    (2, 1, 'Los Relevos', 'Madrid, España', 2, 'Diez años tocando rock de carretera. Cuatro discos, dos furgonetas y un directo que no necesita pantallas.',
     'NEGOTIATING', 6000, 12000, '91.500', 'management@losrelevosbanda.com', 290),
    (3, 1, 'Ánima Rota', 'Bilbao, España', 3, 'Trío de punk melódico. Graban en directo y a la primera. Han tocado en casi todas las salas pequeñas del norte.',
     'AVAILABLE', 1200, 2800, '12.900', 'hola@animarota.es', 280),
    (4, 1, 'Quartet Montjuïc', 'Barcelona, España', 4, 'Piano, contrabajo, batería y saxo. Repertorio propio y estándares poco tocados. Residentes en varios clubs de la ciudad.',
     'CONFIRMED', 900, 1800, '6.400', 'info@quartetmontjuic.cat', 260),
    (5, 1, 'Nora Vidal i els Dies', 'Girona, España', 5, 'Pop en catalán con banda de cinco. Su última gira llenó teatros en Girona, Reus y Palma.',
     'CONFIRMED', 3500, 6500, '37.800', 'contractacio@noravidal.cat', 240),
    (6, 1, 'Soleá Voltaje', 'Sevilla, España', 1, 'Cante, palmas y cajas de ritmos. Un pie en Triana y el otro en la pista de baile.',
     'CONFIRMED', 4000, 7500, '55.100', 'contratacion@soleavoltaje.com', 200),
    (7, 2, 'KRÜMA', 'Berlín, Alemania', 3, 'Techno hipnótico en sesiones de cuatro horas. Pincha solo con vinilo y máquinas.', 'CONFIRMED', 7000, 12000, '120.300', 'agent@krumaberlin.de', 330),
    (8, 2, 'Òrbita 909', 'Barcelona, España', 5, 'Dúo de live con cajas de ritmos. Ningún concierto suena igual porque nada va grabado.', 'CONFIRMED', 1500, 3500, '22.700', 'live@orbita909.com', 310),
    (9, 2, 'Lila Mistral', 'Marsella, Francia', 2, 'House luminoso con flauta y percusión en directo.', 'AVAILABLE', 1800, 3200, '18.900', 'contact@lilamistral.fr', 45),
    (10, 3, 'Rey Bakú', 'Barcelona, España', 4, 'Rap de Nou Barris. «Barri», su primer disco largo, habla de porterías, turnos de noche y campos de tierra.', 'CONFIRMED', 5000, 11000, '140.800', 'mgmt@reybaku.com', 320),
    (11, 3, 'Las Murallas', 'València, España', 2, 'Cuatro voces, dos acordes y mucha prisa. Punk pop para cantar a gritos.', 'CONFIRMED', 900, 2200, '15.300', 'banda@lasmurallasmusica.com', 210),
    (12, 3, 'Hierro Norte', 'Zaragoza, España', 3, 'Metal pesado y lento, con letras sobre minas y trenes.', 'AVAILABLE', 1000, 2400, '9.800', 'hierro@hierronorte.es', 30)
  ) a(n, promotora, nombre, origen, foto, bio, estado, minimo, maximo, seguidores, contacto, alta);

INSERT INTO artist_genres (artist_id, genre) SELECT pg_temp.id(6, n), g FROM (VALUES
    (1, 'INDIE'), (1, 'POP'), (2, 'ROCK'), (2, 'INDIE'), (3, 'PUNK'), (3, 'ROCK'), (4, 'JAZZ'), (5, 'INDIE'), (5, 'POP'), (6, 'FLAMENCO'), (6, 'ELECTRONIC'),
    (7, 'TECHNO'), (8, 'TECHNO'), (8, 'HOUSE'), (9, 'HOUSE'), (9, 'ELECTRONIC'), (10, 'HIP_HOP'), (10, 'TRAP'), (11, 'PUNK'), (11, 'INDIE'), (12, 'METAL')) x(n, g);
INSERT INTO artist_tags (artist_id, tag) SELECT pg_temp.id(6, n), t FROM (VALUES
    (1, 'Agota aforos medios'), (1, 'Puntual'), (2, 'Gira 10 años'), (3, 'Directo potente'), (4, 'Residentes'), (5, 'Teatros'), (6, 'Fusión')) x(n, t);
INSERT INTO artist_explore_profile (artist_id, city, style_tags, sounds_like) SELECT pg_temp.id(6, n), ciudad, estilo, suena FROM (VALUES
    (1, 'Barcelona', 'indie pop,sintetizadores', NULL), (2, 'Madrid', 'rock,carretera', NULL), (3, 'Bilbao', 'punk melódico', 'Los Relevos'),
    (4, 'Barcelona', 'jazz,cuarteto', NULL), (5, 'Girona', 'pop en catalán', 'Vera Llum'), (6, 'Sevilla', 'flamenco,electrónica', NULL),
    (7, 'Berlín', 'techno,vinilo', NULL), (8, 'Barcelona', 'live,cajas de ritmos', 'KRÜMA'), (9, 'Marsella', 'house,percusión', NULL),
    (10, 'Barcelona', 'rap,barrio', NULL), (11, 'València', 'punk pop', 'Ánima Rota'), (12, 'Zaragoza', 'metal,doom', NULL)) x(n, ciudad, estilo, suena);

-- Dossier de prensa (EPK): las fotos. El PDF del dossier se sube a mano si se quiere enseñar.
INSERT INTO epk_asset (id, artist_id, promoter_id, type, label, created_at)
SELECT pg_temp.id(7, n * 10 + f), pg_temp.id(6, n), pg_temp.id(1, 9001), 'PRESS_PHOTO', CASE f WHEN 1 THEN 'Foto de prensa oficial' ELSE 'Foto en directo' END, pg_temp.dia(-150)
  FROM generate_series(1, 6) n, generate_series(1, 2) f;
INSERT INTO epk_asset_version (epk_asset_id, version_number, stored_file, file_name, mime_type, file_size_bytes, uploaded_by_user_id, uploaded_at)
SELECT pg_temp.id(7, n * 10 + f), 1, 'events/covers/concert' || 1 + (n + f) % 5, CASE f WHEN 1 THEN 'prensa.jpg' ELSE 'directo.jpg' END,
       'image/jpeg', 1840000, pg_temp.id(1, 9001)::text, pg_temp.dia(-150)
  FROM generate_series(1, 6) n, generate_series(1, 2) f;

INSERT INTO roster_member (id, artist_id, promoter_id, name, role, phone, email, billing_legal_name, billing_tax_id, billing_address, is_primary)
SELECT pg_temp.id(8, n), pg_temp.id(6, artista), pg_temp.id(1, 9001), nombre, rol, telefono, correo, razon, nif, direccion, principal FROM (VALUES
    (1, 1, 'Berta Casas', 'MANAGEMENT', '+34 600 000 101', 'booking@veralluum.com', 'Llum Baixa S.L.', 'B00000101', 'Carrer de Verdi 12, 08012 Barcelona', TRUE),
    (2, 1, 'Gerard Mora', 'TOUR_MANAGER', '+34 600 000 102', 'gira@veralluum.com', NULL, NULL, NULL, FALSE),
    (3, 2, 'Nacho Herranz', 'MANAGEMENT', '+34 600 000 103', 'management@losrelevosbanda.com', 'Relevos Música S.L.', 'B00000103', 'Calle del Olmo 8, 28012 Madrid', TRUE),
    (4, 3, 'Ane Goikoa', 'BOOKING_AGENT', '+34 600 000 104', 'hola@animarota.es', 'Ánima Rota S.C.', 'J00000104', 'Calle Somera 20, 48005 Bilbao', TRUE),
    (5, 4, 'Pere Alsina', 'OTHER', '+34 600 000 105', 'info@quartetmontjuic.cat', 'Pere Alsina Roig', '00000105X', 'Carrer del Roser 33, 08004 Barcelona', TRUE),
    (6, 5, 'Mireia Planas', 'MANAGEMENT', '+34 600 000 106', 'contractacio@noravidal.cat', 'Els Dies Produccions S.L.', 'B00000106', 'Carrer de la Força 5, 17004 Girona', TRUE),
    (7, 6, 'Rocío Baena', 'BOOKING_AGENT', '+34 600 000 107', 'contratacion@soleavoltaje.com', 'Voltaje Flamenco S.L.', 'B00000107', 'Calle Betis 40, 41010 Sevilla', TRUE)
  ) x(n, artista, nombre, rol, telefono, correo, razon, nif, direccion, principal);

INSERT INTO band_member (id, artist_id, promoter_id, name, role_in_band)
SELECT pg_temp.id(9, n), pg_temp.id(6, artista), pg_temp.id(1, 9001), nombre, rol FROM (VALUES
    (1, 1, 'Vera Llobet', 'Voz y guitarra'), (2, 1, 'Quim Arnau', 'Sintetizadores'), (3, 1, 'Sandra Gil', 'Bajo'), (4, 1, 'Toni Marín', 'Batería'),
    (5, 3, 'Ane Goikoa', 'Voz y bajo'), (6, 3, 'Julen Otxoa', 'Guitarra'), (7, 3, 'Maddi Ruiz', 'Batería'),
    (8, 4, 'Pere Alsina', 'Piano'), (9, 4, 'Rut Farré', 'Contrabajo'), (10, 4, 'Moussa Diop', 'Batería'), (11, 4, 'Helena Sanz', 'Saxo')) x(n, artista, nombre, rol);
INSERT INTO band_member_document (band_member_id, doc_type, document_number, issuing_country, expiry_date) VALUES
    (pg_temp.id(9, 5), 'PASSPORT', 'XDA000105', 'España', pg_temp.dia(24)::date), (pg_temp.id(9, 10), 'RESIDENCE_PERMIT', 'E00000110', 'España', pg_temp.dia(400)::date);
INSERT INTO document_expiry_alert (id, promoter_id, artist_id, band_member_id, document_type, expiry_date, message, created_at) VALUES
    (pg_temp.id(10, 1), pg_temp.id(1, 9001), pg_temp.id(6, 3), pg_temp.id(9, 5), 'PASSPORT', pg_temp.dia(24)::date,
     'El pasaporte de Ane Goikoa (Ánima Rota) caduca el ' || to_char(pg_temp.dia(24), 'DD/MM/YYYY') || '.', pg_temp.dia(-1));

-- Seis meses de seguimiento de cada artista
INSERT INTO artist_metrics_snapshot (id, artist_id, snapshot_date, spotify_popularity, spotify_followers, total_releases)
SELECT pg_temp.id(11, n * 100 + m), pg_temp.id(6, n), pg_temp.dia(-30 * (5 - m) - 1)::date, 24 + n + 2 * m, (4000 + 3100 * n) * (10 + m) / 10, 4 + n % 5
  FROM generate_series(1, 12) n, generate_series(0, 5) m;
INSERT INTO artist_traction_snapshot (id, artist_id, snapshot_date, bandsintown_followers, bandsintown_upcoming_shows)
SELECT pg_temp.id(12, n * 100 + m), pg_temp.id(6, n), pg_temp.dia(-30 * (5 - m) - 1)::date, (700 + 420 * n) * (10 + m) / 10, 2 + (n + m) % 7
  FROM generate_series(1, 12) n, generate_series(0, 5) m;
INSERT INTO artist_traction_city_audience (snapshot_id, city, country, audience_score, source)
SELECT pg_temp.id(12, n * 100 + 5), ciudad, 'España', (tope - 25 * pg_temp.azar(ciudad || n))::int, 'MANUAL'
  FROM generate_series(1, 12) n, (VALUES ('Barcelona', 96), ('Madrid', 88), ('Valencia', 64), ('Bilbao', 52)) c(ciudad, tope);
