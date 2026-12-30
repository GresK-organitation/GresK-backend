-- Las tres cuentas con las que se entra, las otras dos promotoras y el público.
--
-- Los correos y contraseñas llegan de fuera (demo.*): no están en ningún fichero del repositorio. Todos los nombres, empresas
-- y correos son inventados, y con las demás cuentas no se puede entrar: su hash no corresponde a ninguna contraseña.

INSERT INTO accounts (id, email, password_hash, status, created_at) VALUES
    (pg_temp.id(1, 1), current_setting('demo.fan_email'), crypt(current_setting('demo.fan_password'), gen_salt('bf', 12)), 'ACTIVE', pg_temp.dia(-420)),
    (pg_temp.id(1, 9001), current_setting('demo.promoter_email'), crypt(current_setting('demo.promoter_password'), gen_salt('bf', 12)), 'ACTIVE', pg_temp.dia(-400)),
    (pg_temp.id(1, 9002), 'hola@nitelectrica.cat', 'sin-acceso', 'ACTIVE', pg_temp.dia(-380)),
    (pg_temp.id(1, 9003), 'produccion@sotanonueve.es', 'sin-acceso', 'ACTIVE', pg_temp.dia(-350)),
    (pg_temp.id(1, 9004), 'jordi@cuadernodesala.es', 'sin-acceso', 'ACTIVE', pg_temp.dia(-300)),
    (pg_temp.id(1, 9009), current_setting('demo.admin_email'), crypt(current_setting('demo.admin_password'), gen_salt('bf', 12)), 'ACTIVE', pg_temp.dia(-420)),
    -- Por aprobar, para enseñar el panel de administración
    (pg_temp.id(1, 9005), 'info@canciodebarri.cat', 'sin-acceso', 'PENDING', pg_temp.dia(-2));

INSERT INTO account_roles (account_id, role) VALUES
    (pg_temp.id(1, 1), 'USER'), (pg_temp.id(1, 9001), 'PROMOTER'), (pg_temp.id(1, 9002), 'PROMOTER'), (pg_temp.id(1, 9003), 'PROMOTER'),
    (pg_temp.id(1, 9004), 'USER'), (pg_temp.id(1, 9005), 'PROMOTER'), (pg_temp.id(1, 9009), 'ADMIN');

INSERT INTO promoters (id, account_id, email, name, description, logo_asset_id, street, city, country, phone, website, created_at) VALUES
    (pg_temp.id(1, 9001), pg_temp.id(1, 9001), current_setting('demo.promoter_email'), 'Marea Alta Concerts',
     'Promotora de Barcelona con diez años de conciertos en salas de 200 a 2.000 personas. Indie, rock, jazz y flamenco nuevo.',
     'promoters/logos/promoter2', 'Carrer de Blai 41', 'Barcelona', 'España', '+34 930 000 141', 'https://mareaaltaconcerts.com', pg_temp.dia(-400)),
    (pg_temp.id(1, 9002), pg_temp.id(1, 9002), 'hola@nitelectrica.cat', 'Nit Elèctrica',
     'Techno y house en clubs de Barcelona. Sesiones largas, pocos artistas y buen sonido.',
     'promoters/logos/promoter1', 'Carrer de Pallars 210', 'Barcelona', 'España', '+34 930 000 210', 'https://nitelectrica.cat', pg_temp.dia(-380)),
    (pg_temp.id(1, 9003), pg_temp.id(1, 9003), 'produccion@sotanonueve.es', 'Sótano Nueve Producciones',
     'Punk, metal y rap de aquí. Empezaron montando conciertos en un sótano de Sants.',
     'promoters/logos/promoter2', 'Carrer de Sants 309', 'Barcelona', 'España', '+34 930 000 309', 'https://sotanonueve.es', pg_temp.dia(-350)),
    (pg_temp.id(1, 9005), pg_temp.id(1, 9005), 'info@canciodebarri.cat', 'Cançó de Barri',
     'Ciclos de canción de autor en centros cívicos y salas pequeñas.',
     'promoters/logos/promoter1', 'Carrer Gran de Sant Andreu 88', 'Barcelona', 'España', '+34 930 000 188', NULL, pg_temp.dia(-2));

INSERT INTO promoter_genres (promoter_id, genre) VALUES
    (pg_temp.id(1, 9001), 'INDIE'), (pg_temp.id(1, 9001), 'ROCK'), (pg_temp.id(1, 9001), 'JAZZ'), (pg_temp.id(1, 9001), 'FLAMENCO'),
    (pg_temp.id(1, 9002), 'TECHNO'), (pg_temp.id(1, 9002), 'HOUSE'), (pg_temp.id(1, 9002), 'ELECTRONIC'),
    (pg_temp.id(1, 9003), 'PUNK'), (pg_temp.id(1, 9003), 'METAL'), (pg_temp.id(1, 9003), 'TRAP'), (pg_temp.id(1, 9003), 'HIP_HOP'),
    (pg_temp.id(1, 9005), 'INDIE'), (pg_temp.id(1, 9005), 'POP');

-- El público. Del 2 al 13 son la gente a la que sigue el fan de la demo; el resto llena las salas.
CREATE TEMP TABLE publico ON COMMIT DROP AS
SELECT n, pg_temp.id(1, n) AS cuenta, pg_temp.id(1, n) AS usuario, 'lector' || n || '@bustiabcn.cat' AS correo,
       pg_temp.elegir(ARRAY['Laia','Martina','Paula','Júlia','Carla','Sara','Noa','Irene','Alba','Marta','Clara','Nerea','Aitana','Ona','Emma','Jana',
           'Hugo','Martí','Pol','Marc','Àlex','Pablo','Daniel','Adrià','Bruno','Leo','Nil','Oriol','Jan','Unai','Sergi','Raúl','Diego','Arnau','Biel','Teo'], 'nombre' || n)
       || ' ' ||
       pg_temp.elegir(ARRAY['García','Martínez','López','Sánchez','Pérez','Gómez','Ruiz','Fernández','Díaz','Moreno','Muñoz','Romero','Navarro','Torres',
           'Gil','Serra','Puig','Vidal','Soler','Ferrer','Roca','Font','Casals','Pons','Riera','Mas','Costa','Bosch','Ortega','Molina'], 'apellido' || n) AS nombre,
       pg_temp.elegir(ARRAY['Barcelona','Barcelona','Barcelona','Barcelona','Barcelona','Barcelona','Barcelona','L''Hospitalet de Llobregat','Badalona',
           'Sabadell','Terrassa','Girona','Tarragona'], 'ciudad' || n) AS ciudad,
       pg_temp.dia(-60 - (pg_temp.azar('alta' || n) * 330)::int) AS alta
  FROM generate_series(2, 1450) n;
UPDATE publico p SET nombre = a.nombre, ciudad = 'Barcelona' FROM (VALUES
    (2, 'Marta Soler'), (3, 'Pol Riera'), (4, 'Aina Bosch'), (5, 'Dani Cuesta'), (6, 'Noa Castells'), (7, 'Iker Lasa'), (8, 'Berta Quer'),
    (9, 'Omar Benali'), (10, 'Clara Pons'), (11, 'Jan Vilar'), (12, 'Lucía Rey'), (13, 'Teo Andreu')) a(n, nombre) WHERE p.n = a.n;

INSERT INTO accounts (id, email, password_hash, status, created_at) SELECT cuenta, correo, 'sin-acceso', 'ACTIVE', alta FROM publico;
INSERT INTO account_roles (account_id, role) SELECT cuenta, 'USER' FROM publico;
INSERT INTO users (id, account_id, email, name, city, created_at) SELECT usuario, cuenta, correo, nombre, ciudad, alta FROM publico;
INSERT INTO users (id, account_id, email, name, description, city, loyalty_points, created_at) VALUES
    (pg_temp.id(1, 1), pg_temp.id(1, 1), current_setting('demo.fan_email'), 'Júlia Serrat',
     'De sala pequeña y primera fila. Apunto todo lo que veo desde 2019.', 'Barcelona', 640, pg_temp.dia(-420)),
    (pg_temp.id(1, 9004), pg_temp.id(1, 9004), 'jordi@cuadernodesala.es', 'Jordi Casamitjana',
     'Escribo sobre salas de Barcelona en Cuaderno de Sala.', 'Barcelona', 210, pg_temp.dia(-300));
INSERT INTO user_roles (user_id, role) SELECT id, 'USER' FROM users;
INSERT INTO user_genres (user_id, genre) VALUES
    (pg_temp.id(1, 1), 'INDIE'), (pg_temp.id(1, 1), 'JAZZ'), (pg_temp.id(1, 1), 'TECHNO'), (pg_temp.id(1, 1), 'PUNK');
INSERT INTO user_genres (user_id, genre)
SELECT usuario, pg_temp.elegir(ARRAY['ROCK','POP','TECHNO','HIP_HOP','HOUSE','INDIE','METAL','TRAP','JAZZ','FLAMENCO','PUNK'], 'gusto' || n) FROM publico;
