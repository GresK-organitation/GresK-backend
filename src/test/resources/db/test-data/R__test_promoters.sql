-- Las dos promotoras que usan los tests de integración. Solo las carga el perfil test (application-test.yml).
-- El resto de los datos los crea cada test.

INSERT INTO accounts (id, email, password_hash, status) VALUES
    ('11111111-1111-1111-1111-111111111101', 'promotora1@example.com', 'x', 'ACTIVE'),
    ('11111111-1111-1111-1111-111111111102', 'promotora2@example.com', 'x', 'ACTIVE');

INSERT INTO account_roles (account_id, role) VALUES
    ('11111111-1111-1111-1111-111111111101', 'PROMOTER'),
    ('11111111-1111-1111-1111-111111111102', 'PROMOTER');

INSERT INTO promoters (id, account_id, email, name, street, city, country) VALUES
    ('11111111-1111-1111-1111-111111111101', '11111111-1111-1111-1111-111111111101', 'promotora1@example.com', 'Promotora Uno', 'Calle 1', 'Barcelona', 'España'),
    ('11111111-1111-1111-1111-111111111102', '11111111-1111-1111-1111-111111111102', 'promotora2@example.com', 'Promotora Dos', 'Calle 2', 'Barcelona', 'España');
