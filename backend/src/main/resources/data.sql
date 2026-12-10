INSERT INTO administradoras (id, usuario, nombre, rol)
VALUES ('00000000-0000-0000-0000-000000000001', 'mely', 'Mely', 'ADMIN')
ON CONFLICT (usuario) DO NOTHING;
