-- Seed para el perfil por defecto (H2 en memoria)
INSERT INTO products (id, sku, name, description, price, currency, stock, category_id, image_url, active, created_by, created_at, updated_at)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'LAPTOP-001', 'Laptop Pro 15', 'Laptop profesional 15 pulgadas, 32GB RAM', 1499.99, 'USD', 25, 'cat-electronics', NULL, TRUE, 'system', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('22222222-2222-2222-2222-222222222222', 'MOUSE-001', 'Mouse Inalambrico', 'Mouse ergonomico 2.4GHz', 29.99, 'USD', 150, 'cat-electronics', NULL, TRUE, 'system', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('33333333-3333-3333-3333-333333333333', 'DESK-001', 'Escritorio Ajustable', 'Escritorio de altura ajustable electrico', 399.00, 'USD', 8, 'cat-furniture', NULL, TRUE, 'system', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('44444444-4444-4444-4444-444444444444', 'CHAIR-001', 'Silla Ergonomica', 'Silla de oficina con soporte lumbar', 249.50, 'USD', 3, 'cat-furniture', NULL, TRUE, 'system', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
