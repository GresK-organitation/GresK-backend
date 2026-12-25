-- Datos de referencia: lo que la aplicación necesita en todos los entornos, producción incluida.
-- Los datos de ejemplo no van aquí, sino en db/seed-dev (docs/database.md).

-- ── Cláusulas de sistema (contract) ─────────────────────────────────────────────────────────────────────────────────

-- PERFORMANCE
INSERT INTO clause_templates (id, code, category, title, content_template, applicable_types, jurisdiction_scope, system_default) VALUES
('00000000-0000-0000-0001-000000000001', 'SYS-PERFORMANCE-01', 'CUSTOM', 'Objeto del contrato',
 'Las partes contratantes acuerdan mediante el presente contrato la realización de una actuación en directo en las condiciones que a continuación se detallan.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000002', 'SYS-PERFORMANCE-02', 'CUSTOM', 'Fecha, lugar y duración',
 'La actuación tendrá lugar en el recinto y fecha indicados en el apartado de detalles de la actuación. La duración aproximada del show será la especificada, sin incluir el tiempo de prueba de sonido.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000003', 'SYS-PERFORMANCE-03', 'PAYMENT', 'Honorarios',
 'El importe pactado por la actuación es el reflejado en el apartado de condiciones económicas del presente contrato, expresado en la moneda indicada.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000004', 'SYS-PERFORMANCE-04', 'PAYMENT', 'Forma de pago',
 'Los pagos se realizarán de acuerdo con el calendario de pagos especificado en el apartado económico. Todos los importes son netos, libres de comisiones bancarias.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000005', 'SYS-PERFORMANCE-05', 'RIDER_ANNEX', 'Condiciones técnicas',
 'El promotor se compromete a facilitar los medios técnicos descritos en el rider técnico del artista, o equivalentes aprobados expresamente por el artista. El promotor asumirá los costes de producción técnica salvo pacto en contrario.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000006', 'SYS-PERFORMANCE-06', 'CANCELLATION', 'Cancelación por el artista',
 'En caso de cancelación por parte del artista con menos de 30 días de antelación a la fecha del evento, el artista deberá devolver las cantidades ya percibidas y podrá ser objeto de una penalización del 20% del total del caché pactado.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000007', 'SYS-PERFORMANCE-07', 'CANCELLATION', 'Cancelación por el promotor',
 'En caso de cancelación por parte del promotor con menos de 30 días de antelación, el promotor abonará al artista el 50% del total del caché pactado como indemnización, sin perjuicio de las cantidades ya entregadas.',
 '["PERFORMANCE"]', 'ES', TRUE),
('00000000-0000-0000-0001-000000000008', 'SYS-PERFORMANCE-08', 'CUSTOM', 'Jurisdicción y ley aplicable',
 'Para cualquier controversia derivada del presente contrato, las partes se someten expresamente a la jurisdicción y competencia de los Juzgados y Tribunales indicados en el apartado de jurisdicción, con renuncia a cualquier otro fuero.',
 '["PERFORMANCE"]', 'ES', TRUE);

-- REPRESENTATION
INSERT INTO clause_templates (id, code, category, title, content_template, applicable_types, jurisdiction_scope, system_default) VALUES
('00000000-0000-0000-0002-000000000001', 'SYS-REPRESENTATION-01', 'CUSTOM', 'Objeto',
 'La agencia de representación asume la representación artística del artista para la gestión, negociación y contratación de actuaciones en el territorio pactado y durante el periodo de vigencia del presente contrato.',
 '["REPRESENTATION"]', 'ES', TRUE),
('00000000-0000-0000-0002-000000000002', 'SYS-REPRESENTATION-02', 'CUSTOM', 'Duración',
 'El presente contrato entrará en vigor en la fecha de su firma y tendrá una duración de doce (12) meses, renovándose tácitamente por periodos iguales salvo denuncia de cualquiera de las partes con 30 días de antelación.',
 '["REPRESENTATION"]', 'ES', TRUE),
('00000000-0000-0000-0002-000000000003', 'SYS-REPRESENTATION-03', 'PAYMENT', 'Comisión de representación',
 'La agencia percibirá una comisión del quince por ciento (15%) sobre el importe bruto de todos los contratos de actuación conseguidos durante la vigencia de este acuerdo, incluidas las renovaciones y los contratos firmados durante los seis meses posteriores a la extinción.',
 '["REPRESENTATION"]', 'ES', TRUE),
('00000000-0000-0000-0002-000000000004', 'SYS-REPRESENTATION-04', 'CUSTOM', 'Obligaciones de la agencia',
 'La agencia se compromete a: (a) gestionar activamente la agenda de actuaciones del artista; (b) negociar en las mejores condiciones posibles; (c) rendir cuentas detalladas mensualmente; (d) actuar siempre en interés del artista.',
 '["REPRESENTATION"]', 'ES', TRUE),
('00000000-0000-0000-0002-000000000005', 'SYS-REPRESENTATION-05', 'CUSTOM', 'Obligaciones del artista',
 'El artista se compromete a: (a) canalizar toda negociación a través de la agencia; (b) comunicar con antelación suficiente cualquier compromiso previo; (c) mantener vigente su disponibilidad técnica y rider; (d) no establecer acuerdos de representación paralelos en el territorio cubierto.',
 '["REPRESENTATION"]', 'ES', TRUE),
('00000000-0000-0000-0002-000000000006', 'SYS-REPRESENTATION-06', 'CANCELLATION', 'Resolución del contrato',
 'El contrato podrá resolverse anticipadamente por incumplimiento grave de cualquiera de las partes, previa comunicación escrita con 15 días de antelación. La resolución no afectará a los derechos de comisión devengados sobre contratos ya firmados.',
 '["REPRESENTATION"]', 'ES', TRUE);

-- TICKETING
INSERT INTO clause_templates (id, code, category, title, content_template, applicable_types, jurisdiction_scope, system_default) VALUES
('00000000-0000-0000-0003-000000000001', 'SYS-TICKETING-01', 'CUSTOM', 'Objeto',
 'El presente contrato regula las condiciones de venta de entradas para el evento detallado, así como la distribución de los ingresos generados entre las partes.',
 '["TICKETING"]', 'ES', TRUE),
('00000000-0000-0000-0003-000000000002', 'SYS-TICKETING-02', 'PAYMENT', 'Distribución de ingresos',
 'Los ingresos netos por venta de entradas, deducidos los gastos de plataforma y gestión acordados, se distribuirán entre las partes en los porcentajes especificados en el apartado económico.',
 '["TICKETING"]', 'ES', TRUE),
('00000000-0000-0000-0003-000000000003', 'SYS-TICKETING-03', 'CUSTOM', 'Responsabilidad sobre el aforo',
 'El promotor es responsable de garantizar que la venta de entradas no supere la capacidad legal del recinto. La plataforma de venta informará en tiempo real del estado del aforo disponible.',
 '["TICKETING"]', 'ES', TRUE),
('00000000-0000-0000-0003-000000000004', 'SYS-TICKETING-04', 'PAYMENT', 'Liquidación final',
 'La liquidación final de los ingresos por venta de entradas se realizará en un plazo máximo de diez (10) días hábiles tras la celebración del evento, previa presentación del justificante de realización del mismo.',
 '["TICKETING"]', 'ES', TRUE),
('00000000-0000-0000-0003-000000000005', 'SYS-TICKETING-05', 'CANCELLATION', 'Devoluciones y cancelaciones',
 'En caso de cancelación o aplazamiento del evento por causas imputables al promotor, se procederá al reembolso íntegro de las entradas vendidas. Los costes de gestión de devolución correrán a cargo del promotor.',
 '["TICKETING"]', 'ES', TRUE);

-- PRIVATE_FESTIVAL
INSERT INTO clause_templates (id, code, category, title, content_template, applicable_types, jurisdiction_scope, system_default) VALUES
('00000000-0000-0000-0004-000000000001', 'SYS-PRIVATE_FESTIVAL-01', 'CUSTOM', 'Objeto del contrato',
 'El presente contrato regula la organización y producción de un evento privado de entretenimiento en las condiciones económicas, técnicas y artísticas que se detallan a continuación.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000002', 'SYS-PRIVATE_FESTIVAL-02', 'CUSTOM', 'Actuaciones y programación',
 'El promotor/artista se compromete a la realización de las actuaciones artísticas detalladas, con el equipo y la duración especificados. Cualquier modificación en el cartel deberá ser acordada por ambas partes con 15 días de antelación.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000003', 'SYS-PRIVATE_FESTIVAL-03', 'CUSTOM', 'Condiciones del recinto',
 'El contratante facilitará el espacio adecuado para la celebración del evento, incluyendo el acceso con suficiente antelación para el montaje, la infraestructura eléctrica requerida y los elementos de seguridad exigibles por la normativa vigente.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000004', 'SYS-PRIVATE_FESTIVAL-04', 'PAYMENT', 'Honorarios globales',
 'El importe total pactado por la producción artística del evento es el indicado en el apartado económico. Este importe incluye todos los costes artísticos, sin perjuicio de los gastos de producción técnica que se detallan en el rider.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000005', 'SYS-PRIVATE_FESTIVAL-05', 'RIDER_ANNEX', 'Logística y producción técnica',
 'El promotor/contratante asumirá los gastos de alojamiento, manutención y desplazamiento del equipo artístico según las condiciones del rider. Los gastos técnicos de producción (sonido, iluminación, escenario) correrán por cuenta de la parte indicada en el apartado económico.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000006', 'SYS-PRIVATE_FESTIVAL-06', 'FORCE_MAJEURE', 'Cancelación y fuerza mayor',
 'Ambas partes quedan exoneradas de responsabilidad en caso de fuerza mayor debidamente acreditada (causas meteorológicas extremas, decisiones gubernamentales, emergencias sanitarias, etc.). En tal caso se procederá a la devolución de los importes ya abonados, deducidos los gastos irrecuperables acreditados.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE),
('00000000-0000-0000-0004-000000000007', 'SYS-PRIVATE_FESTIVAL-07', 'CONFIDENTIALITY', 'Confidencialidad',
 'Ambas partes se comprometen a mantener en estricta confidencialidad todos los términos económicos del presente contrato, así como cualquier información sensible sobre el evento privado y sus asistentes, durante la vigencia del contrato y durante los dos años siguientes a su extinción.',
 '["PRIVATE_FESTIVAL"]', 'ES', TRUE);

-- ── Plantillas de sistema: una por tipo de contrato, con sus cláusulas (contract) ───────────────────────────────────

INSERT INTO contract_blueprints (id, type, name, clauses)
SELECT t.id::uuid, t.type, t.name,
       jsonb_agg(jsonb_build_object('title', c.title, 'content', c.content_template) ORDER BY c.code)
  FROM (VALUES ('00000000-0000-0000-0083-000000000001', 'PERFORMANCE', 'Actuación en directo'),
               ('00000000-0000-0000-0083-000000000002', 'REPRESENTATION', 'Representación artística'),
               ('00000000-0000-0000-0083-000000000003', 'TICKETING', 'Venta de entradas'),
               ('00000000-0000-0000-0083-000000000004', 'PRIVATE_FESTIVAL', 'Festival privado')) AS t (id, type, name)
  JOIN clause_templates c
    ON c.system_default AND c.active AND jsonb_exists(c.applicable_types, t.type)
 GROUP BY t.id, t.type, t.name;

-- ── Ciudades de Bring Them (discovery) ──────────────────────────────────────────────────────────────────────────────

-- El slug sale de la misma normalización que CitySlug.fromRaw: sin acentos, en minúsculas y con guiones.
INSERT INTO geo_cities (id, slug, display_name, country_code, latitude, longitude, population) VALUES
    ('00000000-0000-0000-00c1-000000000001', 'madrid', 'Madrid', 'ES', 40.4168, -3.7038, 3223000),
    ('00000000-0000-0000-00c1-000000000002', 'barcelona', 'Barcelona', 'ES', 41.3874, 2.1686, 1620000),
    ('00000000-0000-0000-00c1-000000000003', 'valencia', 'Valencia', 'ES', 39.4699, -0.3763, 791000),
    ('00000000-0000-0000-00c1-000000000004', 'sevilla', 'Sevilla', 'ES', 37.3891, -5.9845, 684000),
    ('00000000-0000-0000-00c1-000000000005', 'zaragoza', 'Zaragoza', 'ES', 41.6488, -0.8891, 675000),
    ('00000000-0000-0000-00c1-000000000006', 'malaga', 'Málaga', 'ES', 36.7213, -4.4213, 578000),
    ('00000000-0000-0000-00c1-000000000007', 'murcia', 'Murcia', 'ES', 37.9922, -1.1307, 460000),
    ('00000000-0000-0000-00c1-000000000008', 'palma', 'Palma', 'ES', 39.5696, 2.6502, 419000),
    ('00000000-0000-0000-00c1-000000000009', 'las-palmas-de-gran-canaria', 'Las Palmas de Gran Canaria', 'ES', 28.1235, -15.4363, 379000),
    ('00000000-0000-0000-00c1-000000000010', 'bilbao', 'Bilbao', 'ES', 43.2630, -2.9350, 345000),
    ('00000000-0000-0000-00c1-000000000011', 'alicante', 'Alicante', 'ES', 38.3452, -0.4810, 337000),
    ('00000000-0000-0000-00c1-000000000012', 'cordoba', 'Córdoba', 'ES', 37.8882, -4.7794, 325000),
    ('00000000-0000-0000-00c1-000000000013', 'valladolid', 'Valladolid', 'ES', 41.6523, -4.7245, 298000),
    ('00000000-0000-0000-00c1-000000000014', 'vigo', 'Vigo', 'ES', 42.2406, -8.7207, 295000),
    ('00000000-0000-0000-00c1-000000000015', 'gijon', 'Gijón', 'ES', 43.5322, -5.6611, 271000),
    ('00000000-0000-0000-00c1-000000000016', 'vitoria-gasteiz', 'Vitoria-Gasteiz', 'ES', 42.8467, -2.6716, 253000),
    ('00000000-0000-0000-00c1-000000000017', 'a-coruna', 'A Coruña', 'ES', 43.3623, -8.4115, 245000),
    ('00000000-0000-0000-00c1-000000000018', 'granada', 'Granada', 'ES', 37.1773, -3.5986, 232000),
    ('00000000-0000-0000-00c1-000000000019', 'elche', 'Elche', 'ES', 38.2622, -0.6989, 234000),
    ('00000000-0000-0000-00c1-000000000020', 'oviedo', 'Oviedo', 'ES', 43.3619, -5.8494, 219000),
    ('00000000-0000-0000-00c1-000000000021', 'santa-cruz-de-tenerife', 'Santa Cruz de Tenerife', 'ES', 28.4636, -16.2518, 208000),
    ('00000000-0000-0000-00c1-000000000022', 'badalona', 'Badalona', 'ES', 41.4500, 2.2474, 220000),
    ('00000000-0000-0000-00c1-000000000023', 'cartagena', 'Cartagena', 'ES', 37.6257, -0.9966, 214000),
    ('00000000-0000-0000-00c1-000000000024', 'terrassa', 'Terrassa', 'ES', 41.5638, 2.0089, 224000),
    ('00000000-0000-0000-00c1-000000000025', 'jerez-de-la-frontera', 'Jerez de la Frontera', 'ES', 36.6850, -6.1261, 212000),
    ('00000000-0000-0000-00c1-000000000026', 'sabadell', 'Sabadell', 'ES', 41.5483, 2.1075, 216000),
    ('00000000-0000-0000-00c1-000000000027', 'mostoles', 'Móstoles', 'ES', 40.3223, -3.8649, 208000),
    ('00000000-0000-0000-00c1-000000000028', 'alcala-de-henares', 'Alcalá de Henares', 'ES', 40.4818, -3.3635, 195000),
    ('00000000-0000-0000-00c1-000000000029', 'pamplona', 'Pamplona', 'ES', 42.8125, -1.6458, 203000),
    ('00000000-0000-0000-00c1-000000000030', 'fuenlabrada', 'Fuenlabrada', 'ES', 40.2842, -3.7942, 192000),
    ('00000000-0000-0000-00c1-000000000031', 'almeria', 'Almería', 'ES', 36.8340, -2.4637, 199000),
    ('00000000-0000-0000-00c1-000000000032', 'san-sebastian', 'San Sebastián', 'ES', 43.3183, -1.9812, 188000),
    ('00000000-0000-0000-00c1-000000000033', 'leganes', 'Leganés', 'ES', 40.3272, -3.7635, 187000),
    ('00000000-0000-0000-00c1-000000000034', 'santander', 'Santander', 'ES', 43.4623, -3.8099, 172000),
    ('00000000-0000-0000-00c1-000000000035', 'castellon-de-la-plana', 'Castellón de la Plana', 'ES', 39.9864, -0.0513, 172000),
    ('00000000-0000-0000-00c1-000000000036', 'burgos', 'Burgos', 'ES', 42.3439, -3.6969, 175000),
    ('00000000-0000-0000-00c1-000000000037', 'albacete', 'Albacete', 'ES', 38.9943, -1.8585, 173000),
    ('00000000-0000-0000-00c1-000000000038', 'getafe', 'Getafe', 'ES', 40.3083, -3.7327, 182000),
    ('00000000-0000-0000-00c1-000000000039', 'salamanca', 'Salamanca', 'ES', 40.9701, -5.6635, 143000),
    ('00000000-0000-0000-00c1-000000000040', 'logrono', 'Logroño', 'ES', 42.4627, -2.4449, 151000);
