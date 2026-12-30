-- El trabajo de Marea Alta: riders, contratos, presupuesto, gastos, liquidación, facturas, reservas de fecha y agenda.
--
-- «Costa Brava» (1) es el concierto completo, de la reserva a la liquidación. Ánima Rota (4) está terminado y a medio cerrar, Nora
-- Vidal (10) es hoy, y Los Relevos (13) se está negociando.

INSERT INTO promoter_company_profiles (promoter_id, name, tax_id, address, signatory_name, signatory_role, email, country, tax_resident, footer_text) VALUES
    (pg_temp.id(1, 9001), 'Marea Alta Concerts S.L.', 'B00000041', 'Carrer de Blai 41, 08004 Barcelona', 'Mercè Olivé', 'Administradora',
     current_setting('demo.promoter_email'), 'ES', TRUE, 'Marea Alta Concerts S.L. · Barcelona');

INSERT INTO suppliers (id, promoter_id, name, contact_name, contact_email, contact_phone, service_city, created_at) VALUES
    (pg_temp.id(50, 1), pg_temp.id(1, 9001), 'Tres Fases Sonido', 'Ramón Ibars', 'presupuestos@tresfasessonido.com', '+34 600 000 201', 'Barcelona', pg_temp.dia(-300)),
    (pg_temp.id(50, 2), pg_temp.id(1, 9001), 'Mútua d''Escena', 'Eli Prat', 'eli@mutuadeescena.es', '+34 600 000 202', 'Barcelona', pg_temp.dia(-280)),
    (pg_temp.id(50, 3), pg_temp.id(1, 9001), 'Cartel y Calle', 'Samuel Otero', 'hola@cartelycalle.es', '+34 600 000 203', 'Barcelona', pg_temp.dia(-250)),
    (pg_temp.id(50, 4), pg_temp.id(1, 9001), 'Barra Poblenou Càtering', 'Neus Marí', 'comandes@barrapoblenou.com', '+34 600 000 204', 'Barcelona', pg_temp.dia(-220));
INSERT INTO supplier_specialties (supplier_id, category) VALUES
    (pg_temp.id(50, 1), 'SOUND'), (pg_temp.id(50, 1), 'LIGHTING'), (pg_temp.id(50, 2), 'BACKLINE_RENTAL'), (pg_temp.id(50, 2), 'STAGING'),
    (pg_temp.id(50, 3), 'OTHER'), (pg_temp.id(50, 4), 'CATERING');
INSERT INTO supplier_catalog_items (id, supplier_id, category, item_name, unit_price_amount, unit_price_currency, pricing_unit, lead_time_days, active, position) VALUES
    (pg_temp.id(51, 1), pg_temp.id(50, 1), 'SOUND', 'Técnico de sonido, jornada', 280, 'EUR', 'PER_DAY', 5, TRUE, 0),
    (pg_temp.id(51, 2), pg_temp.id(50, 1), 'SOUND', 'Micrófono inalámbrico de mano', 45, 'EUR', 'PER_UNIT', 3, TRUE, 1),
    (pg_temp.id(51, 3), pg_temp.id(50, 1), 'LIGHTING', 'Refuerzo de luces para sala media', 620, 'EUR', 'FLAT', 7, TRUE, 2),
    (pg_temp.id(51, 4), pg_temp.id(50, 2), 'BACKLINE_RENTAL', 'Batería completa con platos', 160, 'EUR', 'PER_DAY', 4, TRUE, 0),
    (pg_temp.id(51, 5), pg_temp.id(50, 2), 'BACKLINE_RENTAL', 'Amplificador de bajo 4x10', 75, 'EUR', 'PER_DAY', 4, TRUE, 1),
    (pg_temp.id(51, 6), pg_temp.id(50, 4), 'CATERING', 'Cena caliente', 16, 'EUR', 'PER_PERSON', 2, TRUE, 0);

-- ── Riders ──────────────────────────────────────────────────────────────────
INSERT INTO technical_riders (id, artist_id, promoter_id, name, status, sound_check_duration_minutes, sound_check_notes, stage_width_meters, stage_depth_meters,
                              stage_min_height_meters, power_outlets, has_drum_riser, stage_elements, additional_notes, hospitality_notes, created_at, updated_at)
SELECT pg_temp.id(52, n), pg_temp.id(6, artista), pg_temp.id(1, 9001), nombre, estado, prueba, 'Primero batería y bajo; la voz al final.', 8, 6, 3.5, 8, TRUE,
       '[{"elementId":"de300000-0049-4000-8000-000000000001","type":"DRUM_KIT","xPercent":50,"yPercent":25,"rotationDegrees":0,"label":"Batería"},
         {"elementId":"de300000-0049-4000-8000-000000000002","type":"BASS_AMP","xPercent":30,"yPercent":32,"rotationDegrees":0,"label":"Bajo"},
         {"elementId":"de300000-0049-4000-8000-000000000003","type":"GUITAR_AMP","xPercent":70,"yPercent":32,"rotationDegrees":0,"label":"Guitarra"},
         {"elementId":"de300000-0049-4000-8000-000000000004","type":"KEYBOARD","xPercent":18,"yPercent":55,"rotationDegrees":20,"label":"Sintetizadores"},
         {"elementId":"de300000-0049-4000-8000-000000000005","type":"VOCAL_MIC","xPercent":50,"yPercent":75,"rotationDegrees":0,"label":"Voz"},
         {"elementId":"de300000-0049-4000-8000-000000000006","type":"MONITOR","xPercent":50,"yPercent":90,"rotationDegrees":0,"label":"Monitor central"}]'::jsonb,
       notas, 'Camerino con llave, tranquilo y con espejo. Cena antes del concierto, nunca después.', pg_temp.dia(-hace), pg_temp.dia(-hace + 3)
  FROM (VALUES
    (1, 1, 'Vera Llum · Gira «Costa Brava»', 'PUBLISHED', 90, 'Traen su propia mesa de monitores.', 110),
    (2, 5, 'Nora Vidal i els Dies · Teatros y salas', 'PUBLISHED', 75, 'Dos coristas: tres micros iguales.', 70),
    (3, 2, 'Los Relevos · Diez años', 'DRAFT', 60, NULL, 8),
    (4, 3, 'Ánima Rota · Trío', 'PUBLISHED', 45, 'Todo directo a escenario.', 60)) r(n, artista, nombre, estado, prueba, notas, hace);
INSERT INTO rider_staff (rider_id, role, name, position) VALUES
    (pg_temp.id(52, 1), 'Técnica de sonido', 'Lara Bonet', 0), (pg_temp.id(52, 1), 'Road manager', 'Gerard Mora', 1), (pg_temp.id(52, 2), 'Técnico de sonido', 'Joan Tarrés', 0);
INSERT INTO technical_rider_line_items (id, rider_id, category, description, quantity, required, attributes, fulfillment_source, notes, position)
SELECT pg_temp.id(53, r * 100 + n), pg_temp.id(52, r), categoria, texto, cantidad, obligatorio, '{}', origen, nota, n - 1
  FROM generate_series(1, 4) r, (VALUES
    (1, 'SOUND_PA', 'PA adecuada a la sala, con subgraves', 1, TRUE, 'VENUE_STOCK', NULL),
    (2, 'MICROPHONE', 'Micrófono de voz SM58 o similar', 4, TRUE, 'VENUE_STOCK', NULL),
    (3, 'MICROPHONE', 'Juego de micros para batería', 1, TRUE, 'VENUE_STOCK', NULL),
    (4, 'BACKLINE', 'Batería completa con platos', 1, TRUE, 'RENTAL_EXTERNAL', 'La caja la trae la banda.'),
    (5, 'BACKLINE', 'Amplificador de bajo 4x10', 1, TRUE, 'RENTAL_EXTERNAL', NULL),
    (6, 'LIGHTING', 'Contraluz cálido y humo ligero', 1, FALSE, 'VENUE_STOCK', NULL),
    (7, 'CATERING', 'Cena caliente, dos vegetarianas', 7, TRUE, 'RENTAL_EXTERNAL', 'Una persona celíaca.'),
    (8, 'CATERING', 'Agua sin gas, botellas de vidrio', 24, TRUE, 'VENUE_STOCK', NULL),
    (9, 'DRESSING_ROOM', 'Toallas negras', 8, FALSE, 'VENUE_STOCK', NULL),
    (10, 'ACCOMMODATION', 'Habitaciones dobles cerca de la sala', 3, TRUE, 'UNRESOLVED', NULL)
  ) l(n, categoria, texto, cantidad, obligatorio, origen, nota);

-- El rider de hoy, casi todo confirmado, y lo que cuesta cumplirlo
INSERT INTO event_rider_checklists (id, event_id, rider_id, created_at) VALUES
    (pg_temp.id(54, 1), pg_temp.id(20, 1), pg_temp.id(52, 1), pg_temp.dia(-60)), (pg_temp.id(54, 2), pg_temp.id(20, 10), pg_temp.id(52, 2), pg_temp.dia(-20));
INSERT INTO checklist_entries (entry_id, checklist_id, category, description, required, confirmed, confirmed_at, item_id, quantity, position)
SELECT pg_temp.id(55, c.n * 100 + l.position), pg_temp.id(54, c.n), l.category, l.description, l.required, c.n = 1 OR l.position NOT IN (6, 9),
       CASE WHEN c.n = 1 THEN pg_temp.dia(-50) WHEN l.position NOT IN (6, 9) THEN pg_temp.dia(-3) END, l.id, l.quantity, l.position
  FROM (VALUES (1, 1), (2, 2)) c(n, rider) JOIN technical_rider_line_items l ON l.rider_id = pg_temp.id(52, c.rider);
INSERT INTO event_quotes (id, event_id, promoter_id, currency, status, created_at) VALUES (pg_temp.id(56, 1), pg_temp.id(20, 10), pg_temp.id(1, 9001), 'EUR', 'CONFIRMED', pg_temp.dia(-15));
INSERT INTO quote_lines (id, quote_id, rider_type, rider_id, line_item_id, category, description, quantity, fulfillment_source, supplier_id, catalog_item_id,
                         unit_cost_amount, unit_cost_currency, position)
SELECT pg_temp.id(57, l.position + 1), pg_temp.id(56, 1), CASE WHEN l.category = 'CATERING' THEN 'HOSPITALITY' ELSE 'TECHNICAL' END, l.rider_id, l.id, l.category,
       l.description, l.quantity, 'RENTAL_EXTERNAL', pg_temp.id(50, p.proveedor), pg_temp.id(51, p.articulo), p.precio, 'EUR', l.position
  FROM technical_rider_line_items l JOIN (VALUES (3, 2, 4, 160), (4, 2, 5, 75), (6, 4, 6, 16)) p(puesto, proveedor, articulo, precio) ON p.puesto = l.position
 WHERE l.rider_id = pg_temp.id(52, 2);

-- ── Contratos ───────────────────────────────────────────────────────────────
CREATE TEMP TABLE tratos ON COMMIT DROP AS
SELECT t.*, c.cuando, c.sala_nombre, c.titulo, m.billing_legal_name AS razon, m.billing_tax_id AS nif, m.billing_address AS direccion, m.name AS firmante,
       m.email AS correo, pg_temp.dia(-hace) AS creado,
       CASE WHEN retencion > 0 THEN 'IRPF_DOMESTIC' ELSE 'NONE' END AS tipo_retencion
  FROM (VALUES
    -- n, concierto, contacto, estado, caché, retención, días desde que se creó, rider
    (1, 1, 1, 'SIGNED', 5500, 0, 95, 1), (2, 10, 6, 'SIGNED', 4200, 0, 62, 2), (3, 12, 1, 'SIGNED', 9000, 0, 40, 1), (4, 11, 7, 'SENT', 5000, 0, 16, NULL),
    (5, 13, 3, 'DRAFT', 8000, 0, 3, 3), (6, 4, 4, 'SIGNED', 2000, 0, 58, 4), (7, 3, 5, 'SIGNED', 1200, 15, 70, NULL)
  ) t(n, concierto, contacto, estado, cache, retencion, hace, rider)
  JOIN cartel c ON c.n = t.concierto JOIN roster_member m ON m.id = pg_temp.id(8, t.contacto);

INSERT INTO contracts (id, promoter_id, type, status, reference_number, party_a_name, party_a_tax_id, party_a_address, party_a_signatory_name, party_a_signatory_role,
                       party_a_email, party_a_country, party_b_name, party_b_tax_id, party_b_address, party_b_signatory_name, party_b_signatory_role, party_b_email,
                       party_b_country, perf_venue, perf_event_date, perf_duration_minutes, perf_show_time, fee_amount, payment_terms, clauses, jurisdiction,
                       contract_city, contract_date, linked_event_id, linked_artist_id, linked_rider_id, current_version_number, wht_type, wht_rate_percentage,
                       wht_tax_base, wht_withheld_amount, show_id, link_status, created_at, updated_at)
SELECT pg_temp.id(58, n), pg_temp.id(1, 9001), 'PERFORMANCE', estado, 'GRK-' || to_char(creado, 'YYYY') || '-' || lpad(n::text, 3, '0'),
       e.name, e.tax_id, e.address, e.signatory_name, e.signatory_role, e.email, 'ES', razon, nif, direccion, firmante, 'Representante', correo, 'ES',
       sala_nombre, (cuando AT TIME ZONE 'Europe/Madrid')::date, 80, to_char(cuando AT TIME ZONE 'Europe/Madrid', 'HH24:MI'), cache,
       jsonb_build_array(jsonb_build_object('percentage', 50, 'description', 'Anticipo a la firma', 'method', 'Transferencia', 'paid', estado = 'SIGNED' AND n <> 3),
                         jsonb_build_object('percentage', 50, 'description', 'Saldo tras la liquidación', 'method', 'Transferencia', 'paid', n IN (1, 7))),
       jsonb_build_array(
           jsonb_build_object('order', 1, 'title', 'Objeto', 'content', 'El artista actuará en ' || sala_nombre || ' con su formación habitual y un repertorio de 80 minutos.'),
           jsonb_build_object('order', 2, 'title', 'Caché y forma de pago', 'content', 'La promotora pagará el caché pactado en dos plazos: la mitad a la firma y el resto en los diez días siguientes al concierto.'),
           jsonb_build_object('order', 3, 'title', 'Rider', 'content', 'La promotora facilitará el material y la hospitalidad del rider adjunto. Los cambios se acuerdan por escrito.'),
           jsonb_build_object('order', 4, 'title', 'Exclusividad', 'content', 'El artista no actuará en Barcelona ni a menos de 50 km durante los 30 días anteriores al concierto.'),
           jsonb_build_object('order', 5, 'title', 'Cancelación', 'content', 'Si una de las partes cancela con menos de 30 días, abonará a la otra la mitad del caché. No se aplica en caso de fuerza mayor.')),
       'Juzgados de Barcelona', 'Barcelona', (creado AT TIME ZONE 'Europe/Madrid')::date, pg_temp.id(20, concierto), a.artist_id,
       CASE WHEN rider IS NOT NULL THEN pg_temp.id(52, rider) END, CASE n WHEN 1 THEN 2 ELSE 1 END, tipo_retencion, NULLIF(retencion, 0),
       CASE WHEN retencion > 0 THEN cache END, CASE WHEN retencion > 0 THEN cache * retencion / 100.0 END, pg_temp.id(23, concierto), 'LINKED', creado, creado
  FROM tratos JOIN promoter_company_profiles e ON e.promoter_id = pg_temp.id(1, 9001) JOIN roster_member a ON a.id = pg_temp.id(8, tratos.contacto);

INSERT INTO contract_versions (id, contract_id, version_number, status, party_a, party_b, performance_details, financial_terms, clauses, change_summary, created_by,
                               jurisdiction, contract_city, contract_date, created_at)
SELECT pg_temp.id(59, t.n * 10 + v), c.id, v, CASE WHEN v = c.current_version_number THEN 'CURRENT' ELSE 'SUPERSEDED' END,
       jsonb_build_object('name', party_a_name, 'taxId', party_a_tax_id, 'address', party_a_address, 'signatoryName', party_a_signatory_name,
                          'signatoryRole', party_a_signatory_role, 'email', party_a_email, 'country', 'ES', 'taxResident', TRUE),
       jsonb_build_object('name', party_b_name, 'taxId', party_b_tax_id, 'address', party_b_address, 'signatoryName', party_b_signatory_name,
                          'signatoryRole', party_b_signatory_role, 'email', party_b_email, 'country', 'ES', 'taxResident', TRUE),
       jsonb_build_object('venue', perf_venue, 'eventDate', perf_event_date, 'durationMinutes', 80, 'showTime', perf_show_time),
       jsonb_build_object('feeAmount', CASE WHEN v < c.current_version_number THEN 5000 ELSE fee_amount END, 'feeCurrency', 'EUR', 'paymentTerms', payment_terms,
                          'withholdingTax', jsonb_build_object('type', wht_type, 'ratePercentage', wht_rate_percentage, 'taxBase', wht_tax_base, 'withheldAmount', wht_withheld_amount)),
       clauses, CASE v WHEN 1 THEN 'Versión inicial' ELSE 'El caché pasa de 5.000 € a 5.500 €' END, 'Marea Alta Concerts', jurisdiction, contract_city, contract_date,
       c.created_at + (v - 1) * INTERVAL '2 days'
  FROM tratos t JOIN contracts c ON c.id = pg_temp.id(58, t.n), generate_series(1, c.current_version_number) v;
INSERT INTO contract_audit_trail (id, contract_id, action, actor, occurred_at)
SELECT pg_temp.id(60, t.n * 10 + p.paso), pg_temp.id(58, t.n), p.accion, p.quien, t.creado + p.paso * INTERVAL '26 hours'
  FROM tratos t JOIN (VALUES (0, 'CREATED', 'Marea Alta Concerts'), (1, 'VERSION_CREATED', 'Marea Alta Concerts'), (2, 'MARKED_SENT', 'Marea Alta Concerts'),
                             (3, 'SIGNED', 'Marea Alta Concerts')) p(paso, accion, quien)
    ON paso = 0 OR (paso = 1 AND t.n = 1) OR (paso = 2 AND t.estado <> 'DRAFT') OR (paso = 3 AND t.estado = 'SIGNED');

-- ── Presupuesto, gastos y liquidación ───────────────────────────────────────
INSERT INTO event_financial_plans (id, promoter_id, linked_event_id, deviation_threshold_percentage, created_at)
SELECT pg_temp.id(61, n), pg_temp.id(1, 9001), pg_temp.id(20, n), 10, pg_temp.dia(-80) FROM (VALUES (1), (4), (10)) p(n);
INSERT INTO cost_lines (id, plan_id, category, subcategory, description, budgeted_amount, variable_percentage, currency, position)
SELECT pg_temp.id(62, p.concierto * 100 + l.n), pg_temp.id(61, p.concierto), CASE WHEN l.n = 6 THEN 'VARIABLE' ELSE 'FIXED' END, l.tipo, l.texto,
       CASE WHEN l.n < 6 THEN p.importes[l.n] END, CASE WHEN l.n = 6 THEN 5 END, CASE WHEN l.n < 6 THEN 'EUR' END, l.n - 1
  FROM (VALUES (1, ARRAY[5500, 2400, 2500, 600, 180]), (4, ARRAY[2000, 1500, 1550, 400, 180]), (10, ARRAY[4200, 1740, 1810, 460, 180])) p(concierto, importes),
       (VALUES (1, 'ARTIST_FEE', 'Caché'), (2, 'VENUE_RENTAL', 'Alquiler de sala'), (3, 'PRODUCTION', 'Sonido, luces y técnicos'), (4, 'OTHER', 'Cartelería y redes'),
               (5, 'INSURANCE', 'Seguro de responsabilidad civil'), (6, 'TICKETING_COMMISSION', 'Comisión de venta')) l(n, tipo, texto);

INSERT INTO production_expenses (id, promoter_id, show_id, category, beneficiary, concept, budget_amount, budget_percentage, actual_amount, vat_rate, due_date, status, note,
                                 invoice_number, paid_date, payment_method, created_at)
SELECT pg_temp.id(63, g.n), pg_temp.id(1, 9001), pg_temp.id(23, concierto), tipo, quien, concepto, previsto, porcentaje, real, iva,
       (c.cuando AT TIME ZONE 'Europe/Madrid')::date + 15, estado, nota, factura, CASE estado WHEN 'PAID' THEN (c.cuando AT TIME ZONE 'Europe/Madrid')::date + 8 END,
       CASE estado WHEN 'PAID' THEN 'Transferencia' END, c.cuando - INTERVAL '20 days'
  FROM (VALUES
    (1, 1, 'VENUE_RENTAL', 'Paral·lel 62', 'Alquiler y personal de sala', 2400, NULL::numeric, 2460.00, 21, 'PAID', NULL, 'P62-0418'),
    (2, 1, 'PRODUCTION', 'Tres Fases Sonido', 'Técnicos y refuerzo de luces', 2500, NULL, 2590.00, 21, 'PAID', 'Una hora extra de montaje.', 'TF-1182'),
    (3, 1, 'OTHER', 'Cartel y Calle', 'Carteles y campaña en redes', 600, NULL, 640.00, 21, 'PAID', NULL, 'CC-0097'),
    (4, 1, 'OTHER', 'Control de accesos', 'Seis personas en puerta', 800, NULL, 810.00, 21, 'PAID', NULL, 'CA-2210'),
    (5, 1, 'INSURANCE', 'Seguro de responsabilidad civil', NULL, 180, NULL, 180.00, 0, 'PAID', NULL, 'RC-5521'),
    (6, 1, 'TICKETING_COMMISSION', 'Comisión de venta', '5 % de la taquilla', NULL, 5, 816.20, 21, 'PAID', NULL, 'GK-0742'),
    (11, 4, 'VENUE_RENTAL', 'Sala Apolo', 'Alquiler de La [2]', 1500, NULL, 1500.00, 21, 'APPROVED', NULL, 'AP-3307'),
    (12, 4, 'PRODUCTION', 'Tres Fases Sonido', 'Técnicos y microfonía', 1550, NULL, 1790.00, 21, 'REVIEW', 'Cobra dos micros que no se usaron: preguntar.', 'TF-1240'),
    (13, 4, 'OTHER', 'Cartel y Calle', 'Carteles', 400, NULL, 400.00, 21, 'PAID', NULL, 'CC-0121'),
    (14, 4, 'INSURANCE', 'Seguro de responsabilidad civil', NULL, 180, NULL, NULL, NULL, 'MISSING', NULL, NULL),
    (21, 10, 'VENUE_RENTAL', 'Luz de Gas', 'Alquiler y personal de sala', 1740, NULL, 1740.00, 21, 'APPROVED', NULL, 'LG-0881'),
    (22, 10, 'PRODUCTION', 'Mútua d''Escena', 'Batería y ampli de bajo', 235, NULL, NULL, NULL, 'MISSING', NULL, NULL),
    (23, 10, 'OTHER', 'Barra Poblenou Càtering', 'Siete cenas', 112, NULL, NULL, NULL, 'MISSING', NULL, NULL)
  ) g(n, concierto, tipo, quien, concepto, previsto, porcentaje, real, iva, estado, nota, factura) JOIN cartel c ON c.n = g.concierto;

INSERT INTO supplier_invoices (id, promoter_id, linked_event_id, linked_cost_line_id, supplier_name, supplier_tax_id, supplier_address, supplier_country, supplier_email,
                               supplier_invoice_number, amount, tax_amount, total, currency, issue_date, due_date, budgeted_amount_snapshot, deviation_percentage,
                               deviation_exceeds_threshold, status, dispute_reason)
SELECT pg_temp.id(64, f.n), pg_temp.id(1, 9001), pg_temp.id(20, concierto), pg_temp.id(62, concierto * 100 + linea), quien, nif, 'Barcelona', 'ES', correo, numero, base,
       round(base * 0.21, 2), round(base * 1.21, 2), 'EUR', (c.cuando AT TIME ZONE 'Europe/Madrid')::date + 2, (c.cuando AT TIME ZONE 'Europe/Madrid')::date + 32, previsto,
       round((base - previsto) * 100.0 / previsto, 2), (base - previsto) * 100.0 / previsto > 10, estado, motivo
  FROM (VALUES
    (1, 1, 3, 'Tres Fases Sonido', 'B00000201', 'presupuestos@tresfasessonido.com', 'TF-1182', 2590, 2500, 'PAID', NULL),
    (2, 1, 4, 'Cartel y Calle', 'B00000203', 'hola@cartelycalle.es', 'CC-0097', 640, 600, 'PAID', NULL),
    (3, 4, 3, 'Tres Fases Sonido', 'B00000201', 'presupuestos@tresfasessonido.com', 'TF-1240', 1790, 1550, 'DISPUTED', 'Incluye dos micrófonos inalámbricos que no se usaron.')
  ) f(n, concierto, linea, quien, nif, correo, numero, base, previsto, estado, motivo) JOIN cartel c ON c.n = f.concierto;

INSERT INTO settlement_agreements (id, promoter_id, linked_contract_id, linked_event_id, deal_type, guaranteed_amount, artist_percentage, contract_fee_snapshot,
                                   artist_name_snapshot, artist_tax_id_snapshot, artist_country_snapshot, artist_tax_resident_snapshot, snapshotted_at)
SELECT pg_temp.id(65, t.n), pg_temp.id(1, 9001), pg_temp.id(58, t.n), pg_temp.id(20, t.concierto), CASE t.n WHEN 1 THEN 'VERSUS' ELSE 'FLAT_FEE' END, t.cache,
       CASE t.n WHEN 1 THEN 45 END, t.cache, t.razon, t.nif, 'ES', TRUE, t.creado + INTERVAL '4 days'
  FROM tratos t WHERE t.n IN (1, 6, 7);
INSERT INTO settlements (id, settlement_agreement_id, linked_event_id, promoter_id, status, deal_type, gross_box_office, ticket_vat_rate, vat_deducted, net_box_office,
                         ticketing_commission_deducted, guaranteed_component, percentage_component, artist_payable_amount, calculated_at, approved_at)
SELECT pg_temp.id(66, t.n), a.id, a.linked_event_id, a.promoter_id, CASE t.n WHEN 6 THEN 'DRAFT' ELSE 'PAID' END, a.deal_type, b.bruta, 10, b.iva, b.bruta - b.iva - b.comision, b.comision,
       t.cache, p.porcentaje, GREATEST(t.cache, p.porcentaje), LEAST(t.cuando + INTERVAL '2 days', pg_temp.dia(0, '00:05')),
       CASE WHEN t.n <> 6 THEN t.cuando + INTERVAL '5 days' END
  FROM tratos t JOIN settlement_agreements a ON a.id = pg_temp.id(65, t.n) JOIN cartel c ON c.n = t.concierto
  CROSS JOIN LATERAL (SELECT c.vendidas * c.precio::numeric AS bruta, round(c.vendidas * c.precio * 0.05, 2) AS comision,
                             c.vendidas * c.precio::numeric - round(c.vendidas * c.precio::numeric / 1.1, 2) AS iva) b
  CROSS JOIN LATERAL (SELECT round((b.bruta - b.iva - b.comision) * a.artist_percentage / 100, 2) AS porcentaje) p;

INSERT INTO payment_installments (id, promoter_id, purpose, linked_contract_id, linked_settlement_id, amount, description, due_date, status, paid_date, payment_method,
                                  wht_kind, wht_rate_percentage, wht_tax_base, wht_withheld_amount)
SELECT pg_temp.id(67, t.n * 10 + p.plazo), pg_temp.id(1, 9001), CASE p.plazo WHEN 1 THEN 'DEPOSIT' ELSE 'BALANCE' END, pg_temp.id(58, t.n),
       CASE WHEN p.plazo = 2 THEN s.id END, i.importe, CASE p.plazo WHEN 1 THEN 'Anticipo' ELSE 'Saldo' END, f.vence, CASE WHEN f.pagado THEN 'PAID' ELSE 'PENDING' END,
       CASE WHEN f.pagado THEN f.vence END, CASE WHEN f.pagado THEN 'Transferencia' END, t.tipo_retencion, t.retencion,
       i.importe, round(i.importe * t.retencion / 100.0, 2)
  FROM tratos t CROSS JOIN generate_series(1, 2) p(plazo) LEFT JOIN settlements s ON s.id = pg_temp.id(66, t.n)
  CROSS JOIN LATERAL (SELECT CASE p.plazo WHEN 1 THEN t.cache / 2.0 ELSE COALESCE(s.artist_payable_amount, t.cache) - t.cache / 2.0 END AS importe) i
  CROSS JOIN LATERAL (SELECT CASE WHEN p.plazo = 2 THEN (t.cuando AT TIME ZONE 'Europe/Madrid')::date + 8 WHEN t.n = 3 THEN pg_temp.dia(5)::date
                                  ELSE (t.creado AT TIME ZONE 'Europe/Madrid')::date + 7 END AS vence,
                             t.n IN (1, 7) OR (p.plazo = 1 AND t.n <> 3) AS pagado) f
 WHERE t.estado = 'SIGNED';

-- Lo que factura Marea Alta
INSERT INTO invoices (id, promoter_id, linked_event_id, invoice_number, recipient_name, recipient_tax_id, recipient_address, recipient_country, recipient_email, lines,
                      subtotal, tax_amount, total, status, issue_date, due_date, issuer_name, issuer_tax_id, issuer_address, issuer_country, issuer_email)
SELECT pg_temp.id(68, n), pg_temp.id(1, 9001), pg_temp.id(20, concierto),
       'INV-' || to_char(fecha, 'YYYY') || '-' || lpad(row_number() OVER (PARTITION BY to_char(fecha, 'YYYY') ORDER BY fecha)::text, 3, '0'),
       quien, nif, direccion, 'ES', correo,
       jsonb_build_array(jsonb_build_object('description', concepto, 'quantity', 1, 'unitPrice', jsonb_build_object('amount', base, 'currency', 'EUR'), 'taxRatePercentage', 21)),
       base, round(base * 0.21, 2), round(base * 1.21, 2), estado, fecha, fecha + 30, e.name, e.tax_id, e.address, 'ES', e.email
  FROM (SELECT f.*, (c.cuando AT TIME ZONE 'Europe/Madrid')::date + dias_despues AS fecha FROM (VALUES
        (1, 2, 'Barra Poblenou S.L.', 'B00000204', 'Carrer de Pujades 180, 08005 Barcelona', 'comandes@barrapoblenou.com', 'Participación en la barra', 940, 'PAID', 5),
        (2, 1, 'Barra Poblenou S.L.', 'B00000204', 'Carrer de Pujades 180, 08005 Barcelona', 'comandes@barrapoblenou.com', 'Participación en la barra', 1180, 'PAID', 5),
        (3, 1, 'Cartel y Calle S.L.', 'B00000203', 'Carrer de la Cera 21, 08001 Barcelona', 'hola@cartelycalle.es', 'Patrocinio de la presentación de «Costa Brava»', 1500, 'ISSUED', 12)
       ) f(n, concierto, quien, nif, direccion, correo, concepto, base, estado, dias_despues) JOIN cartel c ON c.n = f.concierto) d,
       promoter_company_profiles e;
INSERT INTO invoice_counters (promoter_id, series, year, last_number, last_issue_date)
SELECT promoter_id, 'SALES', extract(year FROM issue_date), count(*), max(issue_date) FROM invoices GROUP BY 1, 3;

-- ── Reservas de fecha ───────────────────────────────────────────────────────
INSERT INTO bookings (id, promoter_id, artist_id, venue_id, venue_name, venue_country, venue_city, event_date, status, hold_expires_at, exclusivity_country,
                      exclusivity_city, exclusivity_radius_km, exclusivity_days_before, exclusivity_days_after, day_sheet_show_date, linked_event_id, linked_contract_id, notes, created_at)
SELECT pg_temp.id(70, b.n), pg_temp.id(1, 9001), pg_temp.id(6, c.artistas[1]), pg_temp.id(4, c.sala), c.sala_nombre, 'España', 'Barcelona', c.cuando, b.estado,
       CASE WHEN b.estado LIKE 'HOLD%' THEN pg_temp.dia(b.vence, '18:00') END, 'España', 'Barcelona', 50, 30, 15,
       CASE WHEN c.n = 10 THEN (c.cuando AT TIME ZONE 'Europe/Madrid')::date END, CASE WHEN c.estado_event IS NOT NULL THEN pg_temp.id(20, c.n) END,
       CASE WHEN t.n IS NOT NULL THEN pg_temp.id(58, t.n) END, b.nota, pg_temp.dia(-30)
  FROM (VALUES (1, 10, 'CONFIRMED', NULL, NULL), (2, 11, 'CONFIRMED', NULL, NULL), (3, 12, 'CONFIRMED', NULL, NULL), (4, 13, 'CONFIRMED', NULL, 'Falta cerrar el caché.'),
               (5, 20, 'HOLD_1', 6, 'Primera opción. La sala tiene otra petición detrás.'), (6, 21, 'HOLD_2', 14, 'Segunda opción: esperamos a que la suelten.'))
       b(n, concierto, estado, vence, nota) JOIN cartel c ON c.n = b.concierto LEFT JOIN tratos t ON t.concierto = c.n;
INSERT INTO booking_milestones (id, booking_id, type, title, offset_days, due_date, status, completed_at)
SELECT pg_temp.id(71, b.n * 10 + h.n), pg_temp.id(70, b.n), h.tipo, h.titulo, h.antes, r.event_date + h.antes * INTERVAL '1 day',
       CASE WHEN r.event_date + h.antes * INTERVAL '1 day' < now() THEN 'COMPLETED' ELSE 'PENDING' END,
       CASE WHEN r.event_date + h.antes * INTERVAL '1 day' < now() THEN r.event_date + h.antes * INTERVAL '1 day' END
  FROM generate_series(1, 4) b(n) JOIN bookings r ON r.id = pg_temp.id(70, b.n),
       (VALUES (1, 'PAYMENT', 'Pagar el anticipo', -45), (2, 'MARKETING_CAMPAIGN', 'Lanzar la campaña', -40), (3, 'RIDER_SUBMISSION', 'Enviar el rider a la sala', -14),
               (4, 'CUSTOM', 'Cerrar horarios con la sala', -7)) h(n, tipo, titulo, antes);
INSERT INTO booking_day_sheet_entries (id, booking_id, entry_time, type, label, notes, sort_order)
SELECT pg_temp.id(72, n), pg_temp.id(70, 1), hora::time, tipo, texto, nota, n - 1 FROM (VALUES
    (1, '15:00', 'LOAD_IN', 'Carga y montaje', 'Por la calle Muntaner'), (2, '16:30', 'SOUNDCHECK', 'Prueba de sonido', NULL), (3, '19:00', 'CATERING', 'Cena', 'Dos vegetarianas y una sin gluten'),
    (4, '20:00', 'DOORS', 'Puertas', NULL), (5, '21:00', 'HEADLINE_SET', 'Nora Vidal i els Dies', '80 minutos'), (6, '23:30', 'LOAD_OUT', 'Recogida', NULL)) h(n, hora, tipo, texto, nota);

-- ── Bitácora y agenda ───────────────────────────────────────────────────────
INSERT INTO show_log_entries (id, show_id, type, actor, occurred_at, description, related_party)
SELECT pg_temp.id(73, l.n), pg_temp.id(23, l.concierto), l.tipo, 'Marea Alta Concerts', LEAST(c.cuando + l.horas * INTERVAL '1 hour', now() - INTERVAL '30 minutes'), l.texto, l.quien
  FROM (VALUES
    (1, 1, 'STATUS_CHANGE', -2280, 'Cambio de estado: BORRADOR -> OPCION_HOLD', NULL),
    (2, 1, 'AGREEMENT', -2200, 'Caché cerrado: 5.500 € garantizados o el 45 % de la taquilla neta, lo que sea más.', 'Vera Llum'),
    (3, 1, 'STATUS_CHANGE', -2190, 'Cambio de estado: OPCION_HOLD -> CONFIRMADO', NULL),
    (4, 1, 'STATUS_CHANGE', -1800, 'Cambio de estado: CONFIRMADO -> EN_VENTA', NULL),
    (5, 1, 'DECISION', -240, 'Ampliamos personal de puerta: quedan menos de 200 entradas.', NULL),
    (6, 1, 'STATUS_CHANGE', -6, 'Cambio de estado: EN_VENTA -> EN_EJECUCION', NULL),
    (7, 1, 'INCIDENT', -3, 'Un canal del escenario con ruido. Tres Fases lo cambia antes de abrir puertas.', 'Tres Fases Sonido'),
    (8, 1, 'STATUS_CHANGE', 4, 'Cambio de estado: EN_EJECUCION -> FINALIZADO', NULL),
    (9, 1, 'STATUS_CHANGE', 216, 'Cambio de estado: FINALIZADO -> LIQUIDADO', NULL),
    (10, 10, 'COMMUNICATION', -28, 'La sala confirma carga a las 15:00.', 'Luz de Gas'),
    (11, 10, 'NOTE', -26, 'Falta confirmar dos habitaciones.', NULL),
    (12, 4, 'INCIDENT', 40, 'La factura de sonido incluye dos micros que no se usaron. Reclamada.', 'Tres Fases Sonido')
  ) l(n, concierto, tipo, horas, texto, quien) JOIN cartel c ON c.n = l.concierto;

INSERT INTO agenda_entries (id, promoter_id, type, title, description, start_at, end_at, all_day, completed, label, linked_entity_type, linked_entity_id, reminder_minutes_before, created_at)
SELECT pg_temp.id(74, n), pg_temp.id(1, 9001), tipo, titulo, detalle, pg_temp.dia(dias, hora::time), CASE WHEN tipo = 'APPOINTMENT' THEN pg_temp.dia(dias, hora::time) + INTERVAL '1 hour' END,
       FALSE, hecho, etiqueta, entidad, CASE entidad WHEN 'EVENT' THEN pg_temp.id(20, ref) WHEN 'ARTIST' THEN pg_temp.id(6, ref) WHEN 'VENUE' THEN pg_temp.id(4, ref) END, aviso, pg_temp.dia(-8)
  FROM (VALUES
    (1, 'TASK', 'Reservar dos habitaciones para Nora Vidal', NULL, 0, '12:00', FALSE, 'Producción', 'EVENT', 10, NULL),
    (2, 'TASK', 'Reclamar la factura TF-1240', 'Cobran dos micros de más.', 1, '10:00', FALSE, 'Finanzas', 'EVENT', 4, 60),
    (3, 'APPOINTMENT', 'Llamada con Los Relevos', 'Cerrar caché y fecha de anuncio.', 2, '11:30', FALSE, 'Contratación', 'ARTIST', 2, 30),
    (4, 'REMINDER', 'Vence el anticipo de Vera Llum', NULL, 5, '09:00', FALSE, 'Finanzas', 'EVENT', 12, 1440),
    (5, 'APPOINTMENT', 'Visita técnica a la Sala 1', NULL, 6, '16:00', FALSE, 'Producción', 'VENUE', 2, 60),
    (6, 'TASK', 'Enviar cartel de Soleá Voltaje a imprenta', NULL, -2, '13:00', TRUE, 'Comunicación', 'EVENT', 11, NULL)
  ) a(n, tipo, titulo, detalle, dias, hora, hecho, etiqueta, entidad, ref, aviso);
