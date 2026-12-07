-- =============================================================
-- 03. Datos iniciales para probar la API
-- Ejecutar conectado a biblioteca_db, después de 02_tablas.sql:
--   psql -U postgres -d biblioteca_db -f 03_datos_iniciales.sql
-- Se puede ejecutar varias veces: ON CONFLICT DO NOTHING no repite filas.
--
-- Usuarios de prueba (contraseñas guardadas con BCrypt):
--   admin@biblioteca.edu  / Admin123*   -> ROLE_ADMIN
--   lector@biblioteca.edu / Lector123*  -> ROLE_USUARIO
--   maria.torres@biblioteca.edu, carlos.ramos@biblioteca.edu y
--   lucia.vargas@biblioteca.edu (inactiva) / Lector123* -> ROLE_USUARIO
-- Préstamos de ejemplo: uno activo, uno vencido y uno devuelto, para que
-- los listados, el historial y /api/prestamos/vencidos muestren datos.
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
     '$2a$10$UFbOxmoqi7hLs9r9pNCaheJyh2avSoFo61kj9a/wLF4dTray0.4me', TRUE),
    ('María Torres', 'maria.torres@biblioteca.edu',
     '$2a$10$UFbOxmoqi7hLs9r9pNCaheJyh2avSoFo61kj9a/wLF4dTray0.4me', TRUE),
    ('Carlos Ramos', 'carlos.ramos@biblioteca.edu',
     '$2a$10$UFbOxmoqi7hLs9r9pNCaheJyh2avSoFo61kj9a/wLF4dTray0.4me', TRUE),
    -- Inactiva: sirve para probar que un usuario desactivado no puede entrar (401)
    ('Lucía Vargas', 'lucia.vargas@biblioteca.edu',
     '$2a$10$UFbOxmoqi7hLs9r9pNCaheJyh2avSoFo61kj9a/wLF4dTray0.4me', FALSE)
ON CONFLICT (email) DO NOTHING;

-- Rol de cada usuario (tabla intermedia del muchos a muchos)
INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r
WHERE u.email = 'admin@biblioteca.edu' AND r.nombre = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u, roles r
WHERE u.email IN ('lector@biblioteca.edu', 'maria.torres@biblioteca.edu',
                  'carlos.ramos@biblioteca.edu', 'lucia.vargas@biblioteca.edu')
  AND r.nombre = 'ROLE_USUARIO'
ON CONFLICT DO NOTHING;

-- Libros (disponibles = totales; al final se descuentan los préstamos activos)
INSERT INTO libros (titulo, autor, isbn, categoria, anio_publicacion, ejemplares_totales, ejemplares_disponibles) VALUES
    ('Cien años de soledad', 'Gabriel García Márquez', '978-0307474728', 'Novela', 1967, 3, 3),
    ('Design Patterns', 'Erich Gamma y otros', '978-0201633610', 'Programación', 1994, 2, 2),
    ('Head First Java', 'Kathy Sierra y Bert Bates', '978-0596009205', 'Programación', 2005, 4, 4),
    ('Database System Concepts', 'Abraham Silberschatz', '978-0073523323', 'Bases de datos', 2010, 2, 2),
    ('Clean Code', 'Robert C. Martin', '978-0132350884', 'Programación', 2008, 3, 3),
    ('Refactoring', 'Martin Fowler', '978-0134757599', 'Programación', 2018, 2, 2),
    ('Introduction to Algorithms', 'Thomas H. Cormen y otros', '978-0262033848', 'Algoritmos', 2009, 2, 2),
    ('La ciudad y los perros', 'Mario Vargas Llosa', '978-8420412146', 'Novela', 1963, 2, 2)
ON CONFLICT (isbn) DO NOTHING;

-- Préstamos de ejemplo. Las fechas se calculan desde hoy (CURRENT_DATE) para que
-- el vencido siempre esté vencido. NOT EXISTS evita repetirlos si se ejecuta de nuevo.
-- 1) Activo y a tiempo: lector@ tiene "Clean Code" desde hace 3 días, vence en 4
INSERT INTO prestamos (libro_id, usuario_id, fecha_prestamo, fecha_limite, fecha_devolucion, estado)
SELECT l.id, u.id, CURRENT_DATE - 3, CURRENT_DATE + 4, NULL, 'ACTIVO'
FROM libros l, usuarios u
WHERE l.isbn = '978-0132350884' AND u.email = 'lector@biblioteca.edu'
  AND NOT EXISTS (SELECT 1 FROM prestamos p WHERE p.libro_id = l.id AND p.usuario_id = u.id);

-- 2) Vencido: maria.torres@ tiene "Design Patterns" y debió devolverlo hace 6 días
INSERT INTO prestamos (libro_id, usuario_id, fecha_prestamo, fecha_limite, fecha_devolucion, estado)
SELECT l.id, u.id, CURRENT_DATE - 20, CURRENT_DATE - 6, NULL, 'ACTIVO'
FROM libros l, usuarios u
WHERE l.isbn = '978-0201633610' AND u.email = 'maria.torres@biblioteca.edu'
  AND NOT EXISTS (SELECT 1 FROM prestamos p WHERE p.libro_id = l.id AND p.usuario_id = u.id);

-- 3) Devuelto: lector@ ya devolvió "Cien años de soledad" (queda en su historial)
INSERT INTO prestamos (libro_id, usuario_id, fecha_prestamo, fecha_limite, fecha_devolucion, estado)
SELECT l.id, u.id, CURRENT_DATE - 30, CURRENT_DATE - 23, CURRENT_DATE - 25, 'DEVUELTO'
FROM libros l, usuarios u
WHERE l.isbn = '978-0307474728' AND u.email = 'lector@biblioteca.edu'
  AND NOT EXISTS (SELECT 1 FROM prestamos p WHERE p.libro_id = l.id AND p.usuario_id = u.id);

-- Disponibles = totales menos los préstamos activos de cada libro
UPDATE libros l
SET ejemplares_disponibles = l.ejemplares_totales
    - (SELECT COUNT(*) FROM prestamos p WHERE p.libro_id = l.id AND p.estado = 'ACTIVO');
