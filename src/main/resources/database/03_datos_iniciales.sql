-- =============================================================
-- 03. Datos iniciales para probar la API
-- Ejecutar conectado a biblioteca_db, después de 02_tablas.sql:
--   psql -U postgres -d biblioteca_db -f 03_datos_iniciales.sql
-- Se puede ejecutar varias veces: ON CONFLICT DO NOTHING no repite filas.
--
-- Usuarios de prueba (contraseñas guardadas con BCrypt):
--   admin@biblioteca.edu  / Admin123*   -> ROLE_ADMIN
--   lector@biblioteca.edu / Lector123*  -> ROLE_USUARIO
-- Si no se ejecuta este script, la API crea igual los roles y el ADMIN
-- al arrancar (clase DataInitializer).
-- =============================================================

-- Roles
INSERT INTO roles (nombre) VALUES ('ROLE_ADMIN')   ON CONFLICT (nombre) DO NOTHING;
INSERT INTO roles (nombre) VALUES ('ROLE_USUARIO') ON CONFLICT (nombre) DO NOTHING;

-- Usuarios
INSERT INTO usuarios (nombre, email, password, activo) VALUES
    ('Administrador', 'admin@biblioteca.edu',
     '$2a$10$vbkZeQpWRg/A/nemqavT1uX.ZPSW24bU7Mwuowr6t3BXbR301qzfO', TRUE),
    ('Lector de Prueba', 'lector@biblioteca.edu',
     '$2a$10$UFbOxmoqi7hLs9r9pNCaheJyh2avSoFo61kj9a/wLF4dTray0.4me', TRUE)
ON CONFLICT (email) DO NOTHING;

-- Rol de cada usuario (tabla intermedia del muchos a muchos)
INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r
WHERE u.email = 'admin@biblioteca.edu' AND r.nombre = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r
WHERE u.email = 'lector@biblioteca.edu' AND r.nombre = 'ROLE_USUARIO'
ON CONFLICT DO NOTHING;

-- Libros (al inicio, disponibles = totales porque no hay préstamos)
INSERT INTO libros (titulo, autor, isbn, categoria, anio_publicacion, ejemplares_totales, ejemplares_disponibles) VALUES
    ('Cien años de soledad', 'Gabriel García Márquez', '978-0307474728', 'Novela', 1967, 3, 3),
    ('Design Patterns', 'Erich Gamma y otros', '978-0201633610', 'Programación', 1994, 2, 2),
    ('Head First Java', 'Kathy Sierra y Bert Bates', '978-0596009205', 'Programación', 2005, 4, 4),
    ('Database System Concepts', 'Abraham Silberschatz', '978-0073523323', 'Bases de datos', 2010, 2, 2)
ON CONFLICT (isbn) DO NOTHING;
