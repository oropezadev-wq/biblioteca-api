# 📚 API Biblioteca Universitaria

Backend REST en **Java 17 + Spring Boot 3** para gestionar libros, usuarios, préstamos y devoluciones de bibliotecas universitarias, con **PostgreSQL**, **JPA/Hibernate**, **Spring Data**, autenticación **JWT sin estado** y control de acceso por roles (`ADMIN`, `USUARIO`).

## Tecnologías
Spring Boot 3.3 · Spring Web · Spring Data JPA (Hibernate) · Spring Security · JWT (jjwt 0.12) · PostgreSQL 16 · Bean Validation · Springdoc OpenAPI (Swagger) · Lombok · Maven

## Requisitos previos
- JDK 17+
- Maven 3.9+ (o usar tu IDE)
- PostgreSQL 14+ (o Docker)

## Instalación y ejecución

### 1. Clonar el repositorio
```bash
git clone <URL_DEL_REPOSITORIO>
cd biblioteca-api
```

### 2. Base de datos PostgreSQL
**Opción A – Docker (recomendada):**
```bash
docker compose up -d
```
**Opción B – PostgreSQL local:** crear la base de datos
```sql
CREATE DATABASE biblioteca_db;
```
Las tablas se crean automáticamente al iniciar (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Configuración
Los valores por defecto están en `src/main/resources/application.properties` y se pueden sobreescribir con variables de entorno:

| Variable | Defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/biblioteca_db` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |
| `JWT_SECRET` | (Base64, cambiar en producción) |
| `JWT_EXPIRATION_MS` | `86400000` (24 h) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@biblioteca.edu` / `Admin123*` |

### 4. Ejecutar
```bash
mvn spring-boot:run
```
La API queda en `http://localhost:8080`.

Al primer arranque se crean los roles y un **usuario ADMIN inicial**:
`admin@biblioteca.edu` / `Admin123*`

## Documentación (Swagger)
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

En Swagger pulsa **Authorize** y pega el token obtenido en `/api/auth/login`.

## Pruebas con Postman
Importar `postman/Biblioteca-API.postman_collection.json`. Ejecutar las carpetas en orden (1 → 4) con *Collection Runner*; los tokens e ids se guardan solos en variables de la colección.

## Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register` | Público (crea rol USUARIO) |
| POST | `/api/auth/login` | Público |
| GET | `/api/libros?q=&page=&size=` | ADMIN, USUARIO |
| GET | `/api/libros/{id}` | ADMIN, USUARIO |
| POST | `/api/libros` | **ADMIN** |
| PUT | `/api/libros/{id}` | **ADMIN** |
| DELETE | `/api/libros/{id}` | **ADMIN** |
| POST | `/api/prestamos` | **ADMIN** |
| PUT | `/api/prestamos/{id}/devolucion` | **ADMIN** |
| GET | `/api/prestamos?estado=` | **ADMIN** |
| GET | `/api/prestamos/usuario/{id}` | **ADMIN** |
| GET | `/api/prestamos/mis-prestamos` | ADMIN, USUARIO (propio historial) |
| GET | `/api/usuarios/me` | ADMIN, USUARIO |
| GET | `/api/usuarios`, `/api/usuarios/{id}` | **ADMIN** |
| POST | `/api/usuarios` | **ADMIN** (asigna roles) |
| PATCH | `/api/usuarios/{id}/estado?activo=` | **ADMIN** |

## Modelo de datos
- `usuarios` ⟷ `roles`: **muchos a muchos** (tabla `usuario_roles`)
- `usuarios` → `prestamos`: **uno a muchos**
- `libros` → `prestamos`: **uno a muchos**

Ver diagrama en `docs/INFORME_TECNICO.md`.

## Manejo de errores
Respuestas JSON uniformes (`@RestControllerAdvice`): `400` validación, `401` token inválido/ausente, `403` sin permisos, `404` no encontrado, `409` conflicto (ISBN duplicado, sin stock, devolución repetida), `500` error interno.

## Reglas de negocio
- Un préstamo descuenta un ejemplar disponible; la devolución lo repone.
- No se presta un libro sin ejemplares ni a un usuario inactivo.
- Un usuario no puede tener dos préstamos activos del mismo libro.

## Estructura
```
src/main/java/com/universidad/biblioteca/
├── config/       Seguridad, OpenAPI, datos iniciales
├── controller/   Endpoints REST
├── dto/          Requests/Responses con validaciones
├── entity/       Entidades JPA
├── exception/    Manejo centralizado de errores
├── repository/   Spring Data JPA
├── security/     JWT (servicio y filtro)
└── service/      Lógica de negocio
```

## Equipo
- Integrante 1 – _nombre_
- Integrante 2 – _nombre_
- Integrante 3 – _nombre_
