-- =============================================================
-- 01. Crear la base de datos de la biblioteca (PostgreSQL)
-- Ejecutar conectado a la base "postgres", por ejemplo:
--   psql -U postgres -f 01_crear_base_de_datos.sql
-- Si la base ya existe, PostgreSQL avisa con un error y no borra nada.
-- Las tablas usan el esquema por defecto "public".
-- =============================================================

CREATE DATABASE biblioteca_db
    WITH ENCODING = 'UTF8';
