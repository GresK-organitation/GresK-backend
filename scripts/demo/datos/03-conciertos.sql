-- 19 conciertos (9 pasados, uno hoy y 9 por venir), sus producciones, las entradas y las valoraciones.

CREATE TEMP TABLE cartel ON COMMIT DROP AS
-- El de hoy es a su hora, salvo que falte mucho: la puerta solo valida desde 6 horas antes y hay que poder enseñarla.
SELECT c.*, CASE WHEN dias = 0 THEN LEAST(pg_temp.dia(dias, hora), date_trunc('hour', now()) + INTERVAL '5 hours') ELSE pg_temp.dia(dias, hora) END AS cuando,
       v.name AS sala_nombre, v.address_street AS calle, v.latitude AS lat, v.longitude AS lon,
       (aforo ->> 'maxCapacity')::int AS plazas, aforo ->> 'label' AS aforo_nombre
  FROM (VALUES
    -- n, promotora, título, artistas, sala, aforo, día, hora, producción, venta, precio, vendidas, géneros, foto, descripción
    (1, 1, 'Vera Llum · Presentació «Costa Brava»', ARRAY[1], 3, 'PLATEA', pg_temp.faltan(-5, 6), '21:00'::time, 'LIQUIDADO', 'FINISHED', 22, 742, ARRAY['INDIE','POP'], 1,
     'El segundo disco de Vera Llum, entero y en orden, con banda completa.'),
    (2, 1, 'Los Relevos + Ánima Rota', ARRAY[2, 3], 2, 'SALA_2', pg_temp.faltan(-9, 5), '20:30', 'LIQUIDADO', 'FINISHED', 24, 655, ARRAY['ROCK','PUNK'], 2,
     'Dos bandas de carretera en la misma noche. Abre Ánima Rota.'),
    (3, 1, 'Quartet Montjuïc · Nit de Reial', ARRAY[4], 5, 'CLUB', pg_temp.faltan(-3, 4), '20:30', 'LIQUIDADO', 'FINISHED', 16, 188, ARRAY['JAZZ'], 4,
     'Repertorio propio y tres estándares que casi nadie toca.'),
    (4, 1, 'Ánima Rota · «Ruido blanco»', ARRAY[3], 1, 'LA_2', pg_temp.faltan(-1, 6), '21:00', 'FINALIZADO', 'FINISHED', 18, 431, ARRAY['PUNK','ROCK'], 3,
     'Presentan «Ruido blanco», grabado en tres días y sin repetir tomas.'),
    (5, 2, 'KRÜMA · Tota la nit', ARRAY[7], 2, 'SALA_1', pg_temp.faltan(-7, 6), '23:59', 'LIQUIDADO', 'FINISHED', 28, 1310, ARRAY['TECHNO'], 3,
     'Seis horas de KRÜMA, solo con vinilo y máquinas.'),
    (6, 2, 'Òrbita 909 en directo', ARRAY[8], 4, 'SALA', pg_temp.faltan(-4, 5), '23:30', 'LIQUIDADO', 'FINISHED', 15, 402, ARRAY['TECHNO','HOUSE'], 5,
     'Live improvisado con cuatro cajas de ritmos en el centro de la sala.'),
    (7, 3, 'Rey Bakú · Escolta', ARRAY[10], 1, 'GRAN', pg_temp.faltan(-11, 5), '21:00', 'LIQUIDADO', 'FINISHED', 20, 1064, ARRAY['HIP_HOP','TRAP'], 4,
     'Escucha previa de «Barri» con invitados del barrio.'),
    (8, 3, 'Las Murallas en Gràcia', ARRAY[11], 6, 'SALA', pg_temp.faltan(-6, 4), '20:30', 'LIQUIDADO', 'FINISHED', 12, 90, ARRAY['PUNK','INDIE'], 2,
     'Noventa personas, cuatro voces y ningún telonero.'),
    (9, 3, 'Hierro Norte · Vía muerta', ARRAY[12], 4, 'SALA', pg_temp.faltan(-10, 6), '21:00', 'LIQUIDADO', 'FINISHED', 18, 389, ARRAY['METAL'], 3,
     'Metal lento sobre trenes que ya no pasan.'),
    (10, 1, 'Nora Vidal i els Dies', ARRAY[5], 8, 'TEATRO', 0, '21:00', 'EN_VENTA', 'PUBLISHED', 18, 534, ARRAY['INDIE','POP'], 5,
     'La gira llega a Barcelona con la banda al completo y un par de canciones nuevas.'),
    (11, 1, 'Soleá Voltaje · Tablao eléctrico', ARRAY[6], 3, 'PLATEA', pg_temp.faltan(1, 5), '21:00', 'EN_VENTA', 'PUBLISHED', 24, 611, ARRAY['FLAMENCO','ELECTRONIC'], 1,
     'Cante, palmas y cajas de ritmos. De pie, para bailar.'),
    (12, 1, 'Vera Llum · Final de gira', ARRAY[1], 2, 'SALA_1', pg_temp.faltan(5, 6), '21:00', 'EN_VENTA', 'PUBLISHED', 26, 1180, ARRAY['INDIE','POP'], 1,
     'El último concierto de «Costa Brava», en la sala más grande que han llenado.'),
    (13, 1, 'Los Relevos · Diez años', ARRAY[2], 1, 'GRAN', pg_temp.faltan(9, 5), '20:30', 'CONFIRMADO', 'DRAFT', 28, 0, ARRAY['ROCK','INDIE'], 2,
     'Diez años de banda y un repertorio elegido por el público.'),
    (14, 1, 'Quartet Montjuïc · Doble sesión', ARRAY[4], 5, 'CLUB', pg_temp.faltan(1, 4), '20:30', 'EN_VENTA', 'PUBLISHED', 16, 74, ARRAY['JAZZ'], 4,
     'Dos pases en una noche. La entrada vale para los dos.'),
    (15, 2, 'Òrbita 909 + Lila Mistral', ARRAY[8, 9], 4, 'SALA', pg_temp.faltan(1, 6), '23:30', 'EN_VENTA', 'PUBLISHED', 17, 318, ARRAY['TECHNO','HOUSE'], 5,
     'Empieza Lila Mistral con flauta y percusión; cierra Òrbita 909.'),
    (16, 2, 'KRÜMA + Òrbita 909', ARRAY[7, 8], 2, 'SALA_1', pg_temp.faltan(3, 6), '23:59', 'EN_VENTA', 'PUBLISHED', 30, 1120, ARRAY['TECHNO'], 3,
     'KRÜMA vuelve a Barcelona. Òrbita 909 abre la noche.'),
    (17, 3, 'Rey Bakú · «Barri»', ARRAY[10], 1, 'GRAN', pg_temp.faltan(2, 5), '21:00', 'EN_VENTA', 'SOLD_OUT', 22, 1200, ARRAY['HIP_HOP','TRAP'], 4,
     'Presentación oficial de «Barri». Entradas agotadas.'),
    (18, 3, 'Las Murallas + Hierro Norte', ARRAY[11, 12], 8, 'TEATRO', pg_temp.faltan(2, 6), '20:30', 'EN_VENTA', 'PUBLISHED', 16, 207, ARRAY['PUNK','METAL'], 2,
     'Prisa y peso en la misma noche.'),
    (19, 2, 'Lila Mistral · Tardeo', ARRAY[9], 7, 'CLUB', pg_temp.faltan(1, 7), '18:00', 'EN_VENTA', 'PUBLISHED', 14, 96, ARRAY['HOUSE','ELECTRONIC'], 2,
     'House de tarde. A las diez, en casa.'),
    -- Sin ficha de venta todavía
    (20, 1, 'Ánima Rota · Gira de primavera', ARRAY[3], 2, 'SALA_2', pg_temp.faltan(12, 6), '21:00', 'OPCION_HOLD', NULL, 18, 0, ARRAY['PUNK'], 3, NULL),
    (21, 1, 'Nits de Jazz · Ciclo', ARRAY[4], 7, 'CLUB', pg_temp.faltan(10, 4), '20:30', 'BORRADOR', NULL, 15, 0, ARRAY['JAZZ'], 4, NULL)
  ) c(n, promotora, titulo, artistas, sala, aforo_codigo, dias, hora, estado_show, estado_event, precio, vendidas, generos, foto, texto)
  JOIN venues v ON v.id = pg_temp.id(4, c.sala)
  JOIN LATERAL jsonb_array_elements(v.capacity_configurations) aforo ON aforo ->> 'code' = c.aforo_codigo;

INSERT INTO events (id, title, promoter_id, status, amount, currency, total_capacity, available_capacity, event_date, cover_image_asset_id, description,
                    venue_id, venue_name_snapshot, venue_street_snapshot, venue_city_snapshot, venue_country_snapshot, venue_latitude_snapshot,
                    venue_longitude_snapshot, created_at)
SELECT pg_temp.id(20, n), titulo, pg_temp.id(1, 9000 + promotora), estado_event, precio, 'EUR', plazas, plazas - vendidas, cuando, 'events/covers/concert' || foto, texto,
       pg_temp.id(4, sala), sala_nombre, calle, 'Barcelona', 'España', lat, lon, LEAST(cuando - INTERVAL '75 days', pg_temp.dia(-12))
  FROM cartel WHERE estado_event IS NOT NULL;

-- Una rebaja de última hora en marcha
UPDATE events SET flash_deal_enabled = TRUE, flash_deal_applied = TRUE, flash_deal_discount_percent = 30, flash_deal_hours_threshold = 168, discounted_amount = 11.20
 WHERE id = pg_temp.id(20, 14);

INSERT INTO event_genres (event_id, genre) SELECT pg_temp.id(20, n), unnest(generos) FROM cartel WHERE estado_event IS NOT NULL;
INSERT INTO event_artists (event_id, position, artist_id)
SELECT pg_temp.id(20, n), puesto - 1, pg_temp.id(6, artista) FROM cartel, unnest(artistas) WITH ORDINALITY a(artista, puesto) WHERE estado_event IS NOT NULL;

-- ── Entradas ────────────────────────────────────────────────────────────────
-- Júlia (1) va a casi todo y su gente (2 a 13) coincide a menudo con ella; el resto de plazas se reparte entre el público.
CREATE TEMP TABLE compras ON COMMIT DROP AS
WITH candidatos AS (
    SELECT c.n AS concierto, p.n AS persona,
           CASE WHEN p.n = 1 THEN CASE WHEN c.n IN (1, 3, 4, 5, 6, 7, 8, 9, 10, 12, 16) THEN -2 ELSE 9 END
                WHEN p.n <= 13 AND pg_temp.azar('va' || c.n || '-' || p.n) < 0.5 THEN -1
                ELSE pg_temp.azar('orden' || c.n || '-' || p.n) END AS prioridad
      FROM cartel c, generate_series(1, 1450) p(n) WHERE c.vendidas > 0),
puestos AS (SELECT *, row_number() OVER (PARTITION BY concierto ORDER BY prioridad, persona) AS puesto FROM candidatos)
SELECT p.concierto, p.persona, pg_temp.id(21, p.concierto * 10000 + p.persona) AS entrada,
       -- Mucha venta al anunciarlo, goteo después y un tirón al final
       c.cuando - INTERVAL '60 days' + (LEAST(c.cuando - INTERVAL '2 hours', now() - INTERVAL '20 minutes') - (c.cuando - INTERVAL '60 days'))
           * CASE WHEN r.forma < 0.3 THEN 0.1 * r.punto WHEN r.forma < 0.75 THEN 0.1 + 0.75 * r.punto ELSE 0.85 + 0.15 * r.punto END AS comprada,
       c.estado_event = 'FINISHED' AND (p.persona <= 13 OR pg_temp.azar('entra' || p.concierto || '-' || p.persona) < 0.94) AS usada
  FROM puestos p JOIN cartel c ON c.n = p.concierto,
       LATERAL (SELECT pg_temp.azar('forma' || p.concierto || '-' || p.persona) AS forma, pg_temp.azar('punto' || p.concierto || '-' || p.persona) AS punto) r
 WHERE p.puesto <= c.vendidas;

INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, used_at, price_paid)
SELECT k.entrada, pg_temp.id(1, k.persona), pg_temp.id(20, k.concierto), k.entrada::text, CASE WHEN k.usada THEN 'USED' ELSE 'PURCHASED' END, k.comprada,
       CASE WHEN k.usada THEN c.cuando - INTERVAL '40 minutes' + INTERVAL '80 minutes' * pg_temp.azar('puerta' || k.entrada) END, c.precio
  FROM compras k JOIN cartel c ON c.n = k.concierto;

-- ── Valoraciones ────────────────────────────────────────────────────────────
-- Una de cada siete personas que entró, más las de Júlia y su gente. A Júlia le falta valorar el último (4).
CREATE TEMP TABLE opiniones ON COMMIT DROP AS
SELECT k.*, c.cuando, 1 + 10000 * k.concierto + k.persona AS n,
       GREATEST(2, LEAST(5, round(3.3 + 0.12 * (k.concierto % 5) + 1.7 * pg_temp.azar('nota' || k.entrada))))::int AS nota
  FROM compras k JOIN cartel c ON c.n = k.concierto
 WHERE k.usada AND NOT (k.persona = 1 AND k.concierto = 4) AND (k.persona <= 13 OR pg_temp.azar('opina' || k.entrada) < 0.14);

INSERT INTO reviews (id, user_id, event_id, ticket_id, artist_rating, sound_rating, ambience_rating, venue_rating, setlist_rating, overall_rating, comment,
                     attendance_verification, created_at, updated_at)
SELECT pg_temp.id(22, n), pg_temp.id(1, persona), pg_temp.id(20, concierto), entrada, LEAST(5, nota + (pg_temp.azar('a' || n) < 0.4)::int),
       GREATEST(1, nota - (pg_temp.azar('s' || n) < 0.35)::int), LEAST(5, nota + (pg_temp.azar('m' || n) < 0.3)::int),
       GREATEST(1, nota - (pg_temp.azar('v' || n) < 0.3)::int), nota, nota,
       CASE WHEN persona <= 13 OR pg_temp.azar('escribe' || n) < 0.45 THEN pg_temp.elegir(CASE WHEN nota >= 4 THEN ARRAY[
           'Sonido limpio desde la primera canción. Se oía la voz hasta en la barra.',
           'Fui sin conocer casi nada y salí con el disco debajo del brazo.',
           'Media hora más y habría sido perfecto. Volvería mañana.',
           'La sala llena y nadie con el móvil en alto. Qué gusto.',
           'El final, con todo el mundo cantando, valió la entrada.',
           'Empezaron puntuales y no bajaron el ritmo en ningún momento.',
           'Mejor en directo que en disco, y el disco ya me gustaba.',
           'Muy buen ambiente y personal de sala majísimo.'] ELSE ARRAY[
           'El concierto bien, pero la cola del guardarropa se comió dos canciones.',
           'Les costó arrancar. La segunda mitad mucho mejor.',
           'Faltaba voz en la mezcla. Desde el fondo no se entendía nada.',
           'Demasiada gente para el tamaño de la sala.'] END, 'texto' || n) END,
       'TICKET_VERIFIED', LEAST(cuando + INTERVAL '10 hours' + INTERVAL '4 days' * pg_temp.azar('cuando' || n), now() - INTERVAL '1 hour'),
       LEAST(cuando + INTERVAL '10 hours' + INTERVAL '4 days' * pg_temp.azar('cuando' || n), now() - INTERVAL '1 hour')
  FROM opiniones;

UPDATE reviews r SET comment = t.texto, artist_rating = t.nota, sound_rating = t.nota, ambience_rating = t.nota, setlist_rating = t.nota, overall_rating = t.nota FROM (VALUES
    (1, 'Tocaron «Costa Brava» entero y en orden. Cuando sonó la última, nadie se movió durante un buen rato.', 5),
    (3, 'Desde la mesa del fondo se oía hasta el pedal del piano. El saxo, de otro planeta.', 5),
    (5, 'Cuatro horas y media sin mirar el reloj. A las cinco puso algo de 1994 y se cayó la sala.', 5),
    (6, 'Cajas de ritmos en el centro y el público alrededor. Más conciertos así, por favor.', 4),
    (7, 'Muy buen directo, aunque los invitados cortaron un poco el ritmo.', 4),
    (8, 'Noventa personas y parecíamos amigos. Me quedé afónica.', 5),
    (9, 'Pesado y lento, como prometían. El volumen, quizá demasiado para La Nau.', 3)) t(concierto, texto, nota)
 WHERE r.id = pg_temp.id(22, 1 + 10000 * t.concierto + 1);

INSERT INTO review_likes (review_id, user_id)
SELECT r.id, pg_temp.id(1, p) FROM reviews r, generate_series(2, 40) p
 WHERE r.comment IS NOT NULL AND r.user_id <> pg_temp.id(1, p) AND pg_temp.azar('util' || r.id || p) < CASE WHEN r.user_id = pg_temp.id(1, 1) THEN 0.5 ELSE 0.05 END;

UPDATE events e SET review_count = m.total, avg_overall_rating = m.general, avg_artist_rating = m.artista, avg_sound_rating = m.sonido,
       avg_ambience_rating = m.ambiente, avg_venue_rating = m.sala, avg_setlist_rating = m.repertorio
  FROM (SELECT event_id, count(*) AS total, avg(overall_rating) AS general, avg(artist_rating) AS artista, avg(sound_rating) AS sonido,
               avg(ambience_rating) AS ambiente, avg(venue_rating) AS sala, avg(setlist_rating) AS repertorio FROM reviews GROUP BY event_id) m
 WHERE m.event_id = e.id;
UPDATE artists a SET events_played = m.conciertos, avg_rating = m.nota
  FROM (SELECT ea.artist_id, count(DISTINCT e.id) AS conciertos, round(avg(r.artist_rating), 1) AS nota
          FROM event_artists ea JOIN events e ON e.id = ea.event_id AND e.status = 'FINISHED' JOIN reviews r ON r.event_id = e.id GROUP BY ea.artist_id) m
 WHERE m.artist_id = a.id;

-- ── Producciones ────────────────────────────────────────────────────────────
INSERT INTO shows (id, promoter_id, name, scheduled_date, status, venue_id, venue_name, venue_street, venue_city, venue_country, venue_latitude, venue_longitude,
                   capacity_config_code, capacity_config_label, confirmed_capacity, hold_placed_at, hold_expires_at, cost_line_items, avg_ticket_price,
                   expected_sellout_percent, simulation_currency, settlement_actual_attendance, settlement_actual_revenue, settlement_actual_costs,
                   settlement_net_result, settlement_settled_at, linked_marketplace_event_id, created_at)
SELECT pg_temp.id(23, n), pg_temp.id(1, 9000 + promotora), titulo, cuando, estado_show, pg_temp.id(4, sala), sala_nombre, calle, 'Barcelona', 'España', lat, lon,
       aforo_codigo, aforo_nombre, plazas, CASE estado_show WHEN 'OPCION_HOLD' THEN pg_temp.dia(-4) END, CASE estado_show WHEN 'OPCION_HOLD' THEN pg_temp.dia(6, '18:00') END,
       jsonb_build_array(
           jsonb_build_object('category', 'ARTIST_FEES', 'label', 'Caché', 'amount', round(plazas * precio * 0.27, -2), 'nature', 'FIXED'),
           jsonb_build_object('category', 'VENUE_RENTAL', 'label', 'Alquiler de sala', 'amount', round(300 + plazas * 2.4, -1), 'nature', 'FIXED'),
           jsonb_build_object('category', 'PRODUCTION_TECHNICAL', 'label', 'Sonido, luces y técnicos', 'amount', round(250 + plazas * 2.6, -1), 'nature', 'FIXED'),
           jsonb_build_object('category', 'MARKETING', 'label', 'Cartelería y redes', 'amount', round(100 + plazas * 0.6, -1), 'nature', 'FIXED'),
           jsonb_build_object('category', 'SECURITY', 'label', 'Control de accesos', 'amount', round(plazas * 0.9, -1), 'nature', 'FIXED'),
           jsonb_build_object('category', 'TICKETING_FEES', 'label', 'Comisión por entrada', 'amount', round(precio * 0.05, 2), 'nature', 'VARIABLE_PER_ATTENDEE')),
       precio, 80, 'EUR',
       cierre.asistentes, cierre.ingresos, cierre.costes, cierre.ingresos - cierre.costes, CASE estado_show WHEN 'LIQUIDADO' THEN cuando + INTERVAL '9 days' END,
       CASE WHEN estado_event IS NOT NULL THEN pg_temp.id(20, n) END, LEAST(cuando - INTERVAL '100 days', pg_temp.dia(-15))
  FROM cartel LEFT JOIN LATERAL (
        SELECT count(*) FILTER (WHERE k.usada) AS asistentes, round(vendidas * precio::numeric / 1.1, 2) + CASE n WHEN 1 THEN 2680 WHEN 2 THEN 940 ELSE 0 END AS ingresos, -- sin IVA, con lo facturado aparte
               -- El primero cuadra con sus facturas (05-produccion.sql)
               CASE n WHEN 1 THEN 13806.91 ELSE round(vendidas * precio / 1.1 * (0.72 + 0.16 * pg_temp.azar('coste' || n))::numeric, 2) END AS costes
          FROM compras k WHERE k.concierto = cartel.n) cierre ON estado_show = 'LIQUIDADO';
