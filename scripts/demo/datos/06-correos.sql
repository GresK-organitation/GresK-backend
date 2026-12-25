-- La bandeja de Marea Alta, con los correos ya clasificados como lo haría la IA: datos sacados, borradores por revisar y una negociación.

CREATE TEMP TABLE correos ON COMMIT DROP AS SELECT * FROM (VALUES
    -- n, hilo, concierto, enviado, remitente, nombre, asunto, días, hora, tipo, confianza, texto
    (1, 'relevos', 13, FALSE, 'management@losrelevosbanda.com', 'Nacho Herranz', 'Los Relevos · Diez años en Apolo', -6, '10:12', 'CACHE', 0.96,
     E'Hola:\n\nNos encaja la fecha en Apolo para el concierto de los diez años. El caché para Barcelona es de 9.000 € más IVA, con el 50 % a la firma. Necesitamos también tres habitaciones dobles.\n\n¿Cómo lo veis?\n\nNacho Herranz'),
    (2, 'relevos', 13, TRUE, NULL, 'Marea Alta Concerts', 'Re: Los Relevos · Diez años en Apolo', -5, '09:40', NULL, NULL,
     E'Hola, Nacho:\n\nCon 28 € de entrada y 1.200 de aforo llegamos a 7.500 € más IVA. El 50 % a la firma nos parece bien y las habitaciones corren de nuestra cuenta.\n\nUn saludo,\nMercè'),
    (3, 'relevos', 13, FALSE, 'management@losrelevosbanda.com', 'Nacho Herranz', 'Re: Los Relevos · Diez años en Apolo', -3, '17:25', 'CACHE', 0.94,
     E'Hola, Mercè:\n\nLo he hablado con la banda. Lo dejamos en 8.000 € más IVA y cerramos. Nos falta saber cuándo se anuncia: queremos hacerlo a la vez que el disco.\n\nNacho'),
    (4, 'nora-horarios', 10, FALSE, 'contractacio@noravidal.cat', 'Mireia Planas', 'Horarios de Luz de Gas', -4, '11:05', 'HORARIO', 0.97,
     E'Bon dia:\n\nLlegamos a las 15:00 para cargar. Prueba de sonido a las 16:30 y concierto a las 21:00, 80 minutos.\n\nMireia'),
    (5, 'nora-horarios', 10, FALSE, 'contractacio@noravidal.cat', 'Mireia Planas', 'Re: Horarios de Luz de Gas', -1, '18:50', 'CAMBIO', 0.91,
     E'Hola de nuevo:\n\nAl final somos siete a cenar, no seis: viene una corista más. Dos vegetarianas y una persona celíaca. ¿Puede ser a las 19:00?\n\nGracias,\nMireia'),
    (6, 'solea-rider', 11, FALSE, 'contratacion@soleavoltaje.com', 'Rocío Baena', 'Rider actualizado de Soleá Voltaje', -2, '12:30', 'RIDER', 0.95,
     E'Buenas:\n\nOs paso los cambios del rider para Paral·lel 62: cuatro micros de voz en vez de tres, tarima de madera de 3 x 2 metros para el baile y dos monitores más delante.\n\nEl resto sigue igual.\n\nRocío'),
    (7, 'factura-1240', 4, FALSE, 'presupuestos@tresfasessonido.com', 'Ramón Ibars', 'Factura TF-1240 · Ánima Rota', -2, '09:15', 'FACTURA', 0.98,
     E'Hola:\n\nFactura TF-1240 del concierto de Ánima Rota en La [2]: 1.790,00 € más IVA (2.165,90 €). Vence a 30 días.\n\nRamón Ibars\nTres Fases Sonido'),
    (8, 'barra-1', 1, FALSE, 'comandes@barrapoblenou.com', 'Neus Marí', 'Liquidación de barra · Vera Llum', -26, '10:00', 'LIQUIDACION', 0.93,
     E'Hola, Mercè:\n\nLa barra de Vera Llum cerró en 7.866,70 €. Vuestro 15 % son 1.180,00 € más IVA. Cuando queráis, facturad.\n\nNeus'),
    (9, 'vera-final', 12, FALSE, 'booking@veralluum.com', 'Berta Casas', 'Final de gira: confirmado', -7, '16:20', 'CONFIRMACION', 0.97,
     E'Hola:\n\nConfirmamos Razzmatazz con la banda completa y dos invitados. Pasadnos cuando podáis la hora de carga.\n\nBerta'),
    (10, 'propuesta-nova', NULL, FALSE, 'banda@lasmurallasmusica.com', 'Las Murallas', '¿Tenéis hueco en primavera?', -1, '20:14', 'OTRO', 0.71,
     E'Hola, Marea Alta:\n\nSomos Las Murallas, de València. Tocamos en Barcelona dentro de poco y nos gustaría volver en primavera con vosotros. Pedimos 1.500 € y furgoneta.\n\n¿Hablamos?'),
    (11, 'anima-contrato', 4, FALSE, 'hola@animarota.es', 'Ane Goikoa', 'Contrato firmado', -55, '13:45', 'CONTRATO', 0.96,
     E'Kaixo:\n\nVa firmado. Nos vemos en Barcelona.\n\nAne'),
    (12, 'nora-hotel', 10, FALSE, 'contractacio@noravidal.cat', 'Mireia Planas', 'Hotel para esta noche', -1, '09:30', 'LOGISTICA', 0.92,
     E'Hola:\n\n¿Tenéis ya las habitaciones? Necesitamos tres dobles cerca de Muntaner y sitio para aparcar la furgoneta.\n\nMireia')
  ) c(n, hilo, concierto, enviado, de, nombre, asunto, dias, hora, tipo, confianza, texto);

INSERT INTO email_messages (id, promoter_id, event_id, message_id_external, thread_id_external, from_address, from_name, to_addresses, subject, body_text, classification,
                            classification_confidence, processing_status, processed_at, received_at, show_id, link_status, direction, created_at)
SELECT pg_temp.id(80, n), pg_temp.id(1, 9001), CASE WHEN concierto IS NOT NULL THEN pg_temp.id(20, concierto) END, 'correo-' || n, 'hilo-' || hilo,
       COALESCE(de, current_setting('demo.promoter_email')), nombre,
       jsonb_build_array(CASE WHEN enviado THEN 'management@losrelevosbanda.com' ELSE current_setting('demo.promoter_email') END), asunto, texto, tipo, confianza, 'DONE',
       pg_temp.dia(dias, hora::time) + INTERVAL '2 minutes', pg_temp.dia(dias, hora::time), CASE WHEN concierto IS NOT NULL THEN pg_temp.id(23, concierto) END,
       CASE WHEN concierto IS NULL THEN 'UNASSIGNED' ELSE 'LINKED' END, CASE WHEN enviado THEN 'OUTBOUND' ELSE 'INBOUND' END, pg_temp.dia(dias, hora::time)
  FROM correos;

INSERT INTO email_entities (id, email_id, entity_type, entity_key, entity_value, confidence, source_snippet, requires_action)
SELECT pg_temp.id(81, row_number() OVER ()), pg_temp.id(80, correo), tipo, clave, valor, confianza, fragmento, accion FROM (VALUES
    (1, 'AMOUNT', 'cache', '9.000 € + IVA', 0.97, 'El caché para Barcelona es de 9.000 € más IVA', TRUE),
    (1, 'CONDITION', 'condiciones_pago', '50 % a la firma', 0.94, 'con el 50 % a la firma', FALSE),
    (1, 'ACCOMMODATION', 'alojamiento', '3 habitaciones dobles', 0.93, 'tres habitaciones dobles', TRUE),
    (3, 'AMOUNT', 'cache', '8.000 € + IVA', 0.96, 'Lo dejamos en 8.000 € más IVA', TRUE),
    (4, 'SCHEDULE_ITEM', 'hora_carga', '15:00', 0.98, 'Llegamos a las 15:00 para cargar', FALSE),
    (4, 'SCHEDULE_ITEM', 'prueba_sonido', '16:30', 0.98, 'Prueba de sonido a las 16:30', FALSE),
    (4, 'SCHEDULE_ITEM', 'hora_concierto', '21:00', 0.98, 'concierto a las 21:00, 80 minutos', FALSE),
    (5, 'CHANGE_DETECTED', 'cenas', 'De 6 a 7 cenas', 0.92, 'somos siete a cenar, no seis', TRUE),
    (5, 'SCHEDULE_ITEM', 'hora_cena', '19:00', 0.88, '¿Puede ser a las 19:00?', TRUE),
    (6, 'RIDER_ITEM', 'micros_voz', '4', 0.96, 'cuatro micros de voz en vez de tres', TRUE),
    (6, 'RIDER_ITEM', 'tarima_baile', 'Madera, 3 x 2 m', 0.95, 'tarima de madera de 3 x 2 metros para el baile', TRUE),
    (6, 'RIDER_ITEM', 'monitores_delante', '4', 0.84, 'dos monitores más delante', TRUE),
    (7, 'AMOUNT', 'total', '2.165,90 €', 0.98, '1.790,00 € más IVA (2.165,90 €)', TRUE),
    (7, 'DATE', 'vencimiento', '30 días', 0.9, 'Vence a 30 días', TRUE),
    (8, 'AMOUNT', 'barra', '1.180,00 € + IVA', 0.95, 'Vuestro 15 % son 1.180,00 € más IVA', FALSE),
    (9, 'VENUE_NAME', 'sala', 'Razzmatazz', 0.98, 'Confirmamos Razzmatazz', FALSE),
    (10, 'AMOUNT', 'cache', '1.500 €', 0.9, 'Pedimos 1.500 € y furgoneta', FALSE),
    (10, 'ARTIST_NAME', 'artista', 'Las Murallas', 0.97, 'Somos Las Murallas, de València', FALSE),
    (12, 'ACCOMMODATION', 'alojamiento', '3 dobles cerca de Muntaner', 0.95, 'tres dobles cerca de Muntaner', TRUE)
  ) e(correo, tipo, clave, valor, confianza, fragmento, accion);

INSERT INTO email_draft_replies (id, email_id, promoter_id, draft_type, subject, body, status, created_at) VALUES
    (pg_temp.id(82, 1), pg_temp.id(80, 5), pg_temp.id(1, 9001), 'CAMBIO', 'Re: Horarios de Luz de Gas',
     E'Hola, Mireia:\n\nApuntado: siete cenas a las 19:00, dos vegetarianas y una sin gluten. Avisamos al càtering.\n\nHasta mañana,\nMercè', 'PENDING_REVIEW', pg_temp.dia(-1, '18:52')),
    (pg_temp.id(82, 2), pg_temp.id(80, 6), pg_temp.id(1, 9001), 'RIDER', 'Re: Rider actualizado de Soleá Voltaje',
     E'Hola, Rocío:\n\nRecibido. Pasamos a la sala los cuatro micros, la tarima de 3 x 2 y los dos monitores de más, y te confirmamos.\n\nUn saludo,\nMercè', 'PENDING_REVIEW', pg_temp.dia(-2, '12:32')),
    (pg_temp.id(82, 3), pg_temp.id(80, 3), pg_temp.id(1, 9001), 'CACHE', 'Re: Los Relevos · Diez años en Apolo',
     E'Hola, Nacho:\n\nDe acuerdo con 8.000 € más IVA. Te paso el contrato esta semana. Para anunciarlo, dinos la fecha del disco y lo cuadramos.\n\nMercè', 'PENDING_REVIEW', pg_temp.dia(-3, '17:27'));

INSERT INTO email_rider_versions (id, event_id, version_number, source_email_id, rider_data, diff_from_prev, created_by, created_at) VALUES
    (pg_temp.id(83, 1), pg_temp.id(20, 11), 1, NULL, '{"micros_voz":"3","monitores_delante":"2","cajas_de_ritmos":"2 canales estéreo"}', NULL, 'MANUAL', pg_temp.dia(-20));

INSERT INTO thread_negotiations (id, promoter_id, thread_id_external, subject, summary, status, terms, changes, open_points, message_count, last_email_id, last_email_at, created_at)
SELECT pg_temp.id(84, 1), pg_temp.id(1, 9001), 'hilo-relevos', 'Los Relevos · Diez años en Apolo',
       'Los Relevos piden 9.000 €, Marea Alta ofrece 7.500 € y la banda propone cerrar en 8.000 € más IVA. Falta la fecha del anuncio.', 'OPEN',
       jsonb_build_array(
           jsonb_build_object('key', 'cache', 'label', 'Caché', 'value', '8.000 € + IVA', 'status', 'PROPOSED', 'proposedBy', 'CONTRAPARTE', 'sourceEmailId', pg_temp.id(80, 3), 'updatedAt', to_jsonb(e.received_at)),
           jsonb_build_object('key', 'condiciones_pago', 'label', 'Condiciones de pago', 'value', '50 % a la firma', 'status', 'AGREED', 'proposedBy', 'CONTRAPARTE', 'sourceEmailId', pg_temp.id(80, 2), 'updatedAt', to_jsonb(e.received_at)),
           jsonb_build_object('key', 'alojamiento', 'label', 'Alojamiento', 'value', '3 habitaciones dobles, a cargo de la promotora', 'status', 'AGREED', 'proposedBy', 'CONTRAPARTE', 'sourceEmailId', pg_temp.id(80, 2), 'updatedAt', to_jsonb(e.received_at))),
       jsonb_build_array(
           jsonb_build_object('termKey', 'cache', 'label', 'Caché', 'from', '9.000 € + IVA', 'to', '7.500 € + IVA', 'emailId', pg_temp.id(80, 2), 'at', to_jsonb(pg_temp.dia(-5, '09:40')), 'note', 'Contraoferta de Marea Alta'),
           jsonb_build_object('termKey', 'cache', 'label', 'Caché', 'from', '7.500 € + IVA', 'to', '8.000 € + IVA', 'emailId', pg_temp.id(80, 3), 'at', to_jsonb(e.received_at), 'note', 'Propuesta para cerrar')),
       '["Fecha del anuncio, a la vez que el disco"]', 3, e.id, e.received_at, pg_temp.dia(-6)
  FROM email_messages e WHERE e.id = pg_temp.id(80, 3);
