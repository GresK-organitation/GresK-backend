-- Datos de ejemplo para desarrollo. Solo los carga el perfil dev (application-dev.yml): nunca llegan a producción.
--
-- Es una migración repetible: Flyway la ejecuta después de las numeradas y otra vez cuando cambia el fichero, así que
-- cada INSERT tiene que poder repetirse (ON CONFLICT DO NOTHING). Lo que ya exista no se toca.
-- El administrador no está aquí: lo crea AdminAccountSeeder con ADMIN_EMAIL y ADMIN_PASSWORD.

-- Con estas cuentas no se puede entrar: el hash no corresponde a ninguna contraseña. Para probar el CRM, registra una
-- promotora y apruébala con el administrador.
INSERT INTO accounts (id, email, password_hash, status) VALUES
    ('11111111-1111-1111-1111-111111111101', 'contacto@barcelonalive.demo', 'sin-acceso', 'ACTIVE'),
    ('11111111-1111-1111-1111-111111111102', 'booking@soundfest.demo', 'sin-acceso', 'ACTIVE')
ON CONFLICT DO NOTHING;

INSERT INTO account_roles (account_id, role) VALUES
    ('11111111-1111-1111-1111-111111111101', 'PROMOTER'),
    ('11111111-1111-1111-1111-111111111102', 'PROMOTER')
ON CONFLICT DO NOTHING;

INSERT INTO promoters (id, account_id, email, name, description, logo_asset_id, street, city, country, phone, website) VALUES
    ('11111111-1111-1111-1111-111111111101', '11111111-1111-1111-1111-111111111101', 'contacto@barcelonalive.demo',
     'Barcelona Live Events', 'Especialistas en festivales de música electrónica, techno y clubbing.',
     'promoters/logos/promoter1', 'Carrer de Mallorca 123', 'Barcelona', 'España', '+34931234567', 'https://barcelonalive.demo'),
    ('11111111-1111-1111-1111-111111111102', '11111111-1111-1111-1111-111111111102', 'booking@soundfest.demo',
     'SoundFest Productions', 'Promotora enfocada en conciertos indie, rock y pop acústico.',
     'promoters/logos/promoter2', 'Av. Diagonal 456', 'Barcelona', 'España', '+34939876543', 'https://soundfest.demo')
ON CONFLICT DO NOTHING;

INSERT INTO promoter_genres (promoter_id, genre) VALUES
    ('11111111-1111-1111-1111-111111111101', 'TECHNO'),
    ('11111111-1111-1111-1111-111111111101', 'ELECTRONIC'),
    ('11111111-1111-1111-1111-111111111102', 'INDIE'),
    ('11111111-1111-1111-1111-111111111102', 'POP')
ON CONFLICT DO NOTHING;

INSERT INTO artists (id, promoter_id, name, origin, bio, status, fee, fee_min, fee_max, followers, contact, events_played, avg_rating) VALUES
    ('33333333-3333-3333-3333-333333333301', '11111111-1111-1111-1111-111111111101', 'Synth Wave Project', 'Barcelona, España',
     'Dúo de electrónica y síntesis analógica en directo.', 'CONFIRMED', '1500 EUR', 1500, 1500, '12500', 'booking@synthwave.demo', 12, 4.85),
    ('33333333-3333-3333-3333-333333333302', '11111111-1111-1111-1111-111111111102', 'Indie Echoes', 'Madrid, España',
     'Banda de indie rock alternativo con potentes directos.', 'CONFIRMED', '2000 EUR', 2000, 2000, '28000', 'contact@indieechoes.demo', 8, 4.70)
ON CONFLICT DO NOTHING;

-- Las fechas cuentan desde el día en que se crea la base: para volver a tener conciertos próximos, recréala.
INSERT INTO events (id, title, promoter_id, status, amount, currency, total_capacity, available_capacity, event_date, cover_image_asset_id,
                    venue_name_snapshot, venue_street_snapshot, venue_city_snapshot, venue_country_snapshot, venue_latitude_snapshot, venue_longitude_snapshot) VALUES
    ('44444444-4444-4444-4444-444444444401', 'Synthwave Night Vol. 1', '11111111-1111-1111-1111-111111111101', 'PUBLISHED', 25.00, 'EUR', 300, 45, CURRENT_TIMESTAMP + INTERVAL '4 hours',
     'events/covers/concert1', 'Sala Razzmatazz 2', 'Carrer de Tànger 98', 'Barcelona', 'España', 41.3977, 2.1911),
    ('44444444-4444-4444-4444-444444444402', 'Indie Rock Live Showcase', '11111111-1111-1111-1111-111111111102', 'PUBLISHED', 18.50, 'EUR', 200, 12, CURRENT_TIMESTAMP + INTERVAL '1 day',
     'events/covers/concert2', 'Sala Apolo', 'Carrer de Nou de la Rambla 113', 'Barcelona', 'España', 41.3745, 2.1689),
    ('44444444-4444-4444-4444-444444444403', 'Techno Underground Session', '11111111-1111-1111-1111-111111111101', 'PUBLISHED', 30.00, 'EUR', 500, 210, CURRENT_TIMESTAMP + INTERVAL '2 days',
     'events/covers/concert3', 'La Terrazza', 'Plaça de Espanya s/n', 'Barcelona', 'España', 41.3688, 2.1481),
    ('44444444-4444-4444-4444-444444444404', 'Acoustic Pop & Soul Night', '11111111-1111-1111-1111-111111111102', 'PUBLISHED', 15.00, 'EUR', 120, 8, CURRENT_TIMESTAMP + INTERVAL '3 days',
     'events/covers/concert4', 'Luz de Gas', 'Carrer de Mallorca 214', 'Barcelona', 'España', 41.3922, 2.1558),
    ('44444444-4444-4444-4444-444444444405', 'Festival Closing Party: Summer Beats', '11111111-1111-1111-1111-111111111101', 'PUBLISHED', 40.00, 'EUR', 1000, 600, CURRENT_TIMESTAMP + INTERVAL '5 days',
     'events/covers/concert5', 'Pachá Barcelona', 'Av. del Litoral 40', 'Barcelona', 'España', 41.3856, 2.1970)
ON CONFLICT DO NOTHING;

INSERT INTO event_genres (event_id, genre) VALUES
    ('44444444-4444-4444-4444-444444444401', 'ELECTRONIC'),
    ('44444444-4444-4444-4444-444444444402', 'INDIE'),
    ('44444444-4444-4444-4444-444444444403', 'TECHNO'),
    ('44444444-4444-4444-4444-444444444404', 'POP'),
    ('44444444-4444-4444-4444-444444444405', 'ELECTRONIC')
ON CONFLICT DO NOTHING;

INSERT INTO event_artists (event_id, position, artist_id) VALUES
    ('44444444-4444-4444-4444-444444444401', 0, '33333333-3333-3333-3333-333333333301'),
    ('44444444-4444-4444-4444-444444444402', 0, '33333333-3333-3333-3333-333333333302'),
    ('44444444-4444-4444-4444-444444444403', 0, '33333333-3333-3333-3333-333333333301'),
    ('44444444-4444-4444-4444-444444444404', 0, '33333333-3333-3333-3333-333333333302'),
    ('44444444-4444-4444-4444-444444444405', 0, '33333333-3333-3333-3333-333333333301')
ON CONFLICT DO NOTHING;
