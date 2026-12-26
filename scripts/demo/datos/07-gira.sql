-- El final de la gira de Vera Llum: València, Madrid y el concierto de Barcelona (12). Falta repartir el hotel de Madrid, para enseñarlo.
--
-- Las personas son inventadas y ninguna necesidad es de salud: solo comida.

CREATE TEMP TABLE parada ON COMMIT DROP AS
SELECT p.*, pg_temp.dia(sabado + dias, hora) AS cuando, (pg_temp.dia(sabado + dias))::date AS fecha
  FROM (SELECT pg_temp.faltan(5, 6) AS sabado) s,
       (VALUES (1, 7, -8, '21:00'::time, 'Sala Moon', 'València'), (2, 8, -7, '20:30', 'La Riviera', 'Madrid'), (3, 3, 0, '21:00', 'Razzmatazz', 'Barcelona'))
       p(n, reserva, dias, hora, sala, ciudad);

INSERT INTO bookings (id, promoter_id, artist_id, venue_name, venue_country, venue_city, event_date, status, exclusivity_country, exclusivity_city,
                      exclusivity_radius_km, exclusivity_days_before, exclusivity_days_after, day_sheet_show_date, created_at)
SELECT pg_temp.id(70, reserva), pg_temp.id(1, 9001), pg_temp.id(6, 1), sala, 'España', ciudad, cuando, 'CONFIRMED', 'España', ciudad, 50, 30, 15, fecha, pg_temp.dia(-40)
  FROM parada WHERE n < 3;
INSERT INTO booking_day_sheet_entries (id, booking_id, entry_time, type, label, notes, sort_order)
SELECT pg_temp.id(72, p.n * 10 + h.n), pg_temp.id(70, p.reserva), h.hora::time, h.tipo, h.texto, h.nota, h.n - 1
  FROM parada p, (VALUES (1, '16:00', 'LOAD_IN', 'Carga y montaje', NULL), (2, '17:30', 'SOUNDCHECK', 'Prueba de sonido', 'Primero batería y bajo'),
                         (3, '19:00', 'CATERING', 'Cena', 'Dos vegetarianas'), (4, '20:00', 'DOORS', 'Puertas', NULL), (5, '21:00', 'HEADLINE_SET', 'Vera Llum', '80 minutos'))
       h(n, hora, tipo, texto, nota) WHERE p.n = 1;

INSERT INTO crew_members (id, promoter_id, name, default_role, contact_phone, contact_email, active, created_at) VALUES
    (pg_temp.id(80, 1), pg_temp.id(1, 9001), 'Gerard Mora', 'Tour manager', '+34 600 000 102', 'gira@veralluum.com', TRUE, pg_temp.dia(-200)),
    (pg_temp.id(80, 2), pg_temp.id(1, 9001), 'Lara Bonet', 'Técnica de sonido', '+34 600 000 121', NULL, TRUE, pg_temp.dia(-190)),
    (pg_temp.id(80, 3), pg_temp.id(1, 9001), 'Iñaki Soler', 'Conductor', '+34 600 000 122', NULL, TRUE, pg_temp.dia(-120));
INSERT INTO crew_member_document (crew_member_id, doc_type, document_number, issuing_country, expiry_date) VALUES
    (pg_temp.id(80, 1), 'NATIONAL_ID', '00000102X', 'España', pg_temp.dia(1500)::date), (pg_temp.id(80, 2), 'NATIONAL_ID', '00000121X', 'España', pg_temp.dia(12)::date);

INSERT INTO tours (id, promoter_id, artist_id, name, start_date, end_date, status, notes, created_at)
SELECT pg_temp.id(81, 1), pg_temp.id(1, 9001), pg_temp.id(6, 1), 'Costa Brava · Final de gira', min(fecha), max(fecha), 'PLANNED',
       'Furgoneta para todos menos la vuelta de Vera, en tren.', pg_temp.dia(-25) FROM parada;
INSERT INTO tour_legs (tour_id, booking_id, sequence_order, show_date, venue_name, venue_city)
SELECT pg_temp.id(81, 1), pg_temp.id(70, reserva), n, fecha, sala, ciudad FROM parada;
INSERT INTO tour_emergency_contacts (tour_id, contact_name, contact_role, contact_phone, contact_notes, position) VALUES
    (pg_temp.id(81, 1), 'Gerard Mora', 'Tour manager', '+34 600 000 102', NULL, 0),
    (pg_temp.id(81, 1), 'Mercè Olivé', 'Marea Alta Concerts', '+34 600 000 100', 'Fuera de horario, por WhatsApp.', 1);
INSERT INTO tour_points_of_interest (tour_id, poi_name, poi_category, poi_address, poi_notes, position) VALUES
    (pg_temp.id(81, 1), 'Menú concertado en València', 'RESTAURANT', 'Junto a la sala', 'Siete personas a las 14:30.', 0),
    (pg_temp.id(81, 1), 'Lavandería en Madrid', 'LAUNDRY', 'A dos calles del hotel', NULL, 1);

INSERT INTO travel_parties (id, tour_id, promoter_id) VALUES (pg_temp.id(82, 1), pg_temp.id(81, 1), pg_temp.id(1, 9001));
INSERT INTO travel_party_members (id, travel_party_id, person_type, person_id, display_name, role, active, preferred_room_type, preferred_roommate_id, position)
SELECT pg_temp.id(83, n), pg_temp.id(82, 1), tipo, pg_temp.id(CASE tipo WHEN 'CREW' THEN 80 ELSE 9 END, persona), nombre, papel, TRUE, habitacion,
       CASE WHEN con IS NOT NULL THEN pg_temp.id(83, con) END, n - 1
  FROM (VALUES
    (1, 'BAND_MEMBER', 1, 'Vera Llobet', 'MUSICIAN', 'SINGLE', NULL::int), (2, 'BAND_MEMBER', 2, 'Quim Arnau', 'MUSICIAN', 'TWIN', 4),
    (3, 'BAND_MEMBER', 3, 'Sandra Gil', 'MUSICIAN', NULL, 6), (4, 'BAND_MEMBER', 4, 'Toni Marín', 'MUSICIAN', 'TWIN', 2),
    (5, 'CREW', 1, 'Gerard Mora', 'TOUR_MANAGER', NULL, NULL), (6, 'CREW', 2, 'Lara Bonet', 'SOUND_ENGINEER', NULL, 3), (7, 'CREW', 3, 'Iñaki Soler', 'DRIVER', NULL, NULL)
  ) m(n, tipo, persona, nombre, papel, habitacion, con);
INSERT INTO travel_party_member_needs (member_id, need_type, need_description, position) VALUES
    (pg_temp.id(83, 3), 'DIETARY', 'Vegetariana', 0), (pg_temp.id(83, 6), 'DIETARY', 'Vegetariana', 0);

INSERT INTO itineraries (id, tour_id, promoter_id) VALUES (pg_temp.id(84, 1), pg_temp.id(81, 1), pg_temp.id(1, 9001));
INSERT INTO itinerary_segments (id, itinerary_id, type, departure_at, departure_location, arrival_at, arrival_location, carrier_or_operator, confirmation_reference, seat_or_capacity_info, notes)
SELECT pg_temp.id(85, t.n), pg_temp.id(84, 1), medio, pg_temp.dia(sabado + dias, sale), desde, pg_temp.dia(sabado + dias, llega), hasta, compania, localizador, plazas, nota
  FROM (SELECT pg_temp.faltan(5, 6) AS sabado) s, (VALUES
    (1, 'GROUND_TRANSPORT', -8, '10:00'::time, 'Barcelona', '14:00'::time, 'València', 'Furgoneta propia', NULL, '9 plazas', 'Salida desde el local de ensayo.'),
    (2, 'GROUND_TRANSPORT', -7, '10:30', 'València', '14:30', 'Madrid', 'Furgoneta propia', NULL, '9 plazas', NULL),
    (3, 'GROUND_TRANSPORT', -6, '11:00', 'Madrid', '17:30', 'Barcelona', 'Furgoneta propia', NULL, '9 plazas', NULL),
    (4, 'TRAIN', -6, '12:00', 'Madrid Atocha', '14:45', 'Barcelona Sants', 'Renfe', 'DEMO12', 'Coche 4, 7A', NULL)) t(n, medio, dias, sale, desde, llega, hasta, compania, localizador, plazas, nota);
INSERT INTO itinerary_segment_travelers (segment_id, traveler_id)
SELECT pg_temp.id(85, t), pg_temp.id(83, p) FROM generate_series(1, 4) t, generate_series(1, 7) p WHERE t < 3 OR (t = 3 AND p > 1) OR (t = 4 AND p = 1);

INSERT INTO rooming_lists (id, tour_id, promoter_id, hotel_name, hotel_address, check_in_date, check_out_date)
SELECT pg_temp.id(86, n), pg_temp.id(81, 1), pg_temp.id(1, 9001), 'Hotel de la gira en ' || ciudad, 'Cerca de ' || sala, fecha, fecha + 1 FROM parada WHERE n < 3;
INSERT INTO rooming_list_allotments (rooming_list_id, room_type, quantity, cost_amount, cost_currency, position)
SELECT pg_temp.id(86, h), tipo, cuantas, precio, 'EUR', posicion
  FROM generate_series(1, 2) h, (VALUES ('SINGLE', 1, 68, 0), ('TWIN', 3, 84, 1)) a(tipo, cuantas, precio, posicion);
INSERT INTO room_assignments (id, rooming_list_id, room_type, room_number, position)
SELECT pg_temp.id(87, n), pg_temp.id(86, 1), CASE n WHEN 1 THEN 'SINGLE' ELSE 'TWIN' END, numero, n - 1 FROM (VALUES (1, '301'), (2, '302'), (3, '304'), (4, '305')) r(n, numero);
INSERT INTO room_assignment_occupants (assignment_id, occupant_id, occupant_order)
SELECT pg_temp.id(87, habitacion), pg_temp.id(83, persona), orden FROM (VALUES (1, 1, 0), (2, 2, 0), (2, 4, 1), (3, 3, 0), (3, 6, 1), (4, 5, 0), (4, 7, 1)) o(habitacion, persona, orden);
