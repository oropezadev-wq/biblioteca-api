# API Biblioteca Universitaria

API REST en **Java 17 + Spring Boot 3** para gestionar el catálogo de libros, los usuarios, los préstamos y las devoluciones de una biblioteca universitaria. Guarda los datos en **PostgreSQL** con **JPA/Hibernate** y **Spring Data JPA**, y protege el acceso con **Spring Security + JWT** (accessToken y refreshToken) y dos roles: `ADMIN` y `USUARIO`.

Proyecto final del curso **Desarrollo de los Componentes del Negocio** (IDAT).

## Tecnologías

Spring Boot 3.3 · Spring Web · Spring Data JPA (Hibernate) · Spring Security · JWT (jjwt 0.12) · PostgreSQL 16 · Bean Validation · Springdoc OpenAPI (Swagger) · Lombok · MapStruct 1.6 · Maven (wrapper incluido)

## Requisitos previos

- JDK 17 o superior
- PostgreSQL 14 o superior (o Docker)
- Maven no hace falta: el proyecto trae el wrapper `mvnw`

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd biblioteca-api
```

### 2. Base de datos

**Opción A – Docker:**

```bash
docker compose up -d
```

**Opción B – PostgreSQL instalado:** crear la base vacía.

```sql
CREATE DATABASE biblioteca_db;
```

Al arrancar, Hibernate crea las tablas solo (`spring.jpa.hibernate.ddl-auto=update`) y `DataInitializer` crea los roles y el ADMIN inicial.

**Scripts SQL de respaldo** (`src/main/resources/database/`): sirven para crear la base a mano, sin depender de Hibernate. Usan el esquema `public` y se pueden ejecutar más de una vez.

| Script | Qué hace | Cómo se ejecuta |
|---|---|---|
| `01_crear_base_de_datos.sql` | Crea `biblioteca_db` | `psql -U postgres -f 01_crear_base_de_datos.sql` |
| `02_tablas.sql` | Crea las 5 tablas con sus claves y relaciones | `psql -U postgres -d biblioteca_db -f 02_tablas.sql` |
| `03_datos_iniciales.sql` | Roles, 5 usuarios de prueba, 8 libros y 3 préstamos (activo, vencido y devuelto) | `psql -U postgres -d biblioteca_db -f 03_datos_iniciales.sql` |

Usuarios de prueba del script 03: `admin@biblioteca.edu` / `Admin123*` (ADMIN); `lector@biblioteca.edu`, `maria.torres@biblioteca.edu` y `carlos.ramos@biblioteca.edu` / `Lector123*` (USUARIO); `lucia.vargas@biblioteca.edu` está inactiva (su login da 401). El lector tiene un préstamo activo y uno devuelto, y María uno vencido (aparece en `/api/prestamos/vencidos`).

### 3. Configuración

Los valores están en `src/main/resources/application.properties`; la clase `AppProperties` los lee con el prefijo `app` y los valida al arrancar (si falta la clave JWT, la API no inicia y dice por qué). Se pueden cambiar con variables de entorno:

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/biblioteca_db` |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `postgres` |
| `JWT_SECRET` | clave de desarrollo en Base64 (cambiarla fuera del curso) |
| `JWT_EXPIRATION_MINUTES` | `30` (accessToken) |
| `JWT_REFRESH_EXPIRATION_MINUTES` | `10080` (refreshToken, 7 días) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@biblioteca.edu` / `Admin123*` |

CORS: `app.cors.allowed-origins=http://localhost:4200,http://localhost:3000` (Angular y React).

Tipo de cambio: `app.tipo-cambio.url=https://open.er-api.com/v6/latest/USD`, `app.tipo-cambio.moneda=PEN` y `app.tipo-cambio.timeout-segundos=3`.

### 4. Ejecutar

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`.

## Documentación con Swagger

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI (JSON): http://localhost:8080/v3/api-docs

Pulsar **Authorize** y pegar el `accessToken` que devuelve `/api/auth/login`.

## Pruebas con Postman

Importar `postman/Biblioteca-API.postman_collection.json` y ejecutarla con **Collection Runner** en orden (carpetas 1 a 6, 46 peticiones). Cada corrida crea su propio usuario y su propio libro, así que se puede repetir sobre la misma base. Los tokens y los ids se guardan solos en variables de la colección, y cada petición trae una respuesta de ejemplo.

## Autenticación

1. `POST /api/auth/login` devuelve un **accessToken** (30 minutos) y un **refreshToken** (7 días).
2. Cada petición protegida lleva `Authorization: Bearer <accessToken>`.
3. Cuando el accessToken vence, `POST /api/auth/refresh` con el refreshToken entrega tokens nuevos sin volver a escribir la contraseña.

El filtro `JwtAuthenticationFilter` solo acepta accessToken: un refreshToken usado como Bearer responde 401. Un usuario desactivado pierde el acceso aunque su token siga vigente. Si el ADMIN le cambia el correo, sus tokens dejan de valer y debe iniciar sesión otra vez.

**Login – entrada:**

```json
{ "email": "admin@biblioteca.edu", "password": "Admin123*" }
```

**Login – salida (200):**

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  "tipo": "Bearer",
  "expiraEnMinutos": 30,
  "usuario": { "id": 1, "nombre": "Administrador", "email": "admin@biblioteca.edu", "activo": true, "roles": ["ROLE_ADMIN"] }
}
```

**Refresco – entrada:** `{ "refreshToken": "eyJhbGciOiJIUzM4NCJ9..." }` → misma salida que el login.

## Endpoints y permisos por rol

| Método | Ruta | Público | USUARIO | ADMIN |
|---|---|:---:|:---:|:---:|
| POST | `/api/auth/register` | ✔ | | |
| POST | `/api/auth/login` | ✔ | | |
| POST | `/api/auth/refresh` | ✔ | | |
| GET | `/api/libros?q=&page=&size=&sort=` | | ✔ | ✔ |
| GET | `/api/libros/{id}` | | ✔ | ✔ |
| POST | `/api/libros` | | | ✔ |
| PUT | `/api/libros/{id}` | | | ✔ |
| DELETE | `/api/libros/{id}` | | | ✔ |
| POST | `/api/prestamos` | | | ✔ |
| PUT | `/api/prestamos/{id}/devolucion` | | | ✔ |
| GET | `/api/prestamos?estado=ACTIVO` o `DEVUELTO` | | | ✔ |
| GET | `/api/prestamos/vencidos` | | | ✔ |
| GET | `/api/prestamos/usuario/{usuarioId}` | | | ✔ |
| GET | `/api/prestamos/mis-prestamos` | | ✔ (solo los suyos) | ✔ |
| GET | `/api/usuarios/me` | | ✔ | ✔ |
| GET | `/api/usuarios`, `/api/usuarios?nombre=` (búsqueda por nombre), `/api/usuarios/{id}` | | | ✔ |
| POST | `/api/usuarios` (con roles) | | | ✔ |
| PUT | `/api/usuarios/{id}` (editar; la contraseña es opcional) | | | ✔ |
| PATCH | `/api/usuarios/{id}/estado?activo=` | | | ✔ |
| DELETE | `/api/usuarios/{id}` (solo si no tiene préstamos; `@Secured`) | | | ✔ |
| GET | `/api/tipo-cambio` | | ✔ | ✔ |

Sin token, toda ruta protegida responde **401**; con un rol que no alcanza, **403**. Las reglas están en `SecurityConfig` (por URL) y se repiten con `@PreAuthorize` en cada controlador. Eliminar usuario usa `@Secured("ROLE_ADMIN")`: hace lo mismo, pero solo acepta nombres de rol, mientras que `@PreAuthorize` acepta expresiones (`hasAnyRole`, condiciones).

### Ejemplos de entrada y salida

**Crear libro** – `POST /api/libros` (ADMIN):

```json
{ "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "978-0132350884",
  "categoria": "Programación", "anioPublicacion": 2008, "ejemplaresTotales": 3 }
```

Salida (201):

```json
{ "id": 13, "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "978-0132350884",
  "categoria": "Programación", "anioPublicacion": 2008, "ejemplaresTotales": 3, "ejemplaresDisponibles": 3 }
```

**Registrar préstamo** – `POST /api/prestamos` (ADMIN). `diasPrestamo` es opcional (por defecto 14, máximo 60):

```json
{ "usuarioId": 2, "libroId": 13, "diasPrestamo": 7 }
```

Salida (201):

```json
{ "id": 7, "libroId": 13, "libroTitulo": "Clean Code", "usuarioId": 2, "usuarioNombre": "Ana Pérez",
  "fechaPrestamo": "2026-12-05", "fechaLimite": "2026-12-12", "fechaDevolucion": null, "estado": "ACTIVO" }
```

**Devolución** – `PUT /api/prestamos/7/devolucion` (ADMIN): responde el mismo préstamo con `"estado": "DEVUELTO"` y la fecha de devolución.

## Consumo de una API externa: tipo de cambio

`GET /api/tipo-cambio` consulta el dólar en https://open.er-api.com (gratuita, sin clave) con **RestTemplate** (`client/TipoCambioCliente`). Corta a los 3 segundos si la API no conecta o no responde; en ese caso, o si la respuesta no trae el valor, responde **503**.

```json
{ "monedaOrigen": "USD", "monedaDestino": "PEN", "valor": 3.478524, "consultadoEn": "2026-12-05T05:07:05.9915665" }
```

## Modelo de datos

```mermaid
erDiagram
    USUARIOS ||--o{ USUARIO_ROLES : tiene
    ROLES ||--o{ USUARIO_ROLES : "se asigna en"
    USUARIOS ||--o{ PRESTAMOS : solicita
    LIBROS ||--o{ PRESTAMOS : "se presta en"
    USUARIOS {
        bigint id PK
        varchar nombre
        varchar email UK
        varchar password
        boolean activo
    }
    ROLES {
        bigint id PK
        varchar nombre UK
    }
    USUARIO_ROLES {
        bigint usuario_id PK, FK
        bigint rol_id PK, FK
    }
    LIBROS {
        bigint id PK
        varchar titulo
        varchar autor
        varchar isbn UK
        varchar categoria
        int anio_publicacion
        int ejemplares_totales
        int ejemplares_disponibles
    }
    PRESTAMOS {
        bigint id PK
        bigint libro_id FK
        bigint usuario_id FK
        date fecha_prestamo
        date fecha_limite
        date fecha_devolucion
        varchar estado
    }
```

- `usuarios` ⟷ `roles`: **muchos a muchos** con la tabla intermedia `usuario_roles` (`@ManyToMany` + `@JoinTable`).
- `usuarios` → `prestamos` y `libros` → `prestamos`: **uno a muchos** (`@OneToMany` / `@ManyToOne`). Un préstamo une a un usuario con un libro y además guarda fechas y estado; por eso es una entidad propia y no una tabla intermedia simple.

**Consulta SQL nativa** (`UsuarioRepository.buscarPorNombre`, `@Query(nativeQuery = true)`): la búsqueda de usuarios por nombre, escrita en SQL de PostgreSQL.

**Consultas propias** (`PrestamoRepository`, JPQL con `@Query`): listados con `join fetch` (préstamo, libro y usuario en un solo SELECT) y préstamos vencidos. `LibroRepository.buscarParaActualizar` bloquea la fila del libro (`SELECT ... FOR UPDATE`) para que dos préstamos simultáneos del último ejemplar no lo presten dos veces.

## Reglas de negocio y validaciones

- Un préstamo descuenta un ejemplar disponible; la devolución lo repone.
- No se presta un libro sin ejemplares, ni a un usuario inactivo, ni dos veces el mismo libro al mismo usuario.
- No se elimina un libro con ejemplares prestados ni con préstamos en el historial.
- El ISBN debe tener 10 o 13 dígitos (guiones opcionales) y no se repite. El correo no se repite, aunque cambien las mayúsculas.
- Las entidades también validan: disponibles ≤ totales y fecha límite posterior a la fecha del préstamo.

## Manejo de errores

`GlobalExceptionHandler` (`@RestControllerAdvice`) responde siempre con el mismo formato:

```json
{
  "timestamp": "2026-12-05T00:20:52.5594106",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Error de validación",
  "ruta": "/api/auth/register",
  "detalles": {
    "email": "Email inválido",
    "nombre": "El nombre es obligatorio",
    "password": "La contraseña debe tener al menos 8 caracteres"
  }
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal escrito, parámetro faltante, rol inexistente, orden por un campo que no existe |
| 401 | Sin token, token vencido o alterado, credenciales incorrectas, usuario inactivo |
| 403 | El rol no tiene permiso |
| 404 | Recurso o ruta inexistente |
| 405 | Método HTTP no permitido en la ruta |
| 409 | ISBN o correo repetido, sin ejemplares, préstamo o devolución repetidos, libro o usuario con historial, el ADMIN intenta eliminar, desactivar o quitarse el rol ADMIN en su propia cuenta |
| 415 | El cuerpo no se envió como JSON |
| 503 | La API de tipo de cambio no respondió |
| 500 | Error inesperado (queda registrado en el log) |

## Estructura

```
src/main/java/com/universidad/biblioteca/
├── client/       Cliente HTTP de la API de tipo de cambio (RestTemplate)
├── config/       AppProperties, CORS, seguridad, Swagger y datos iniciales
├── controller/   Endpoints REST
├── dto/          Datos de entrada y salida, con validaciones
├── entity/       Entidades JPA
├── exception/    Excepciones propias y manejo centralizado de errores
├── mapper/       MapStruct: de entidad a DTO (la implementación se genera al compilar)
├── repository/   Spring Data JPA y consultas JPQL propias
├── security/     JWT: servicio y filtro
└── service/      Lógica de negocio
src/main/resources/database/   Scripts SQL de respaldo
postman/                       Colección de Postman
```

## Equipo

- Lopez Marmanillo, Abraham Sebastiam
- Oropeza Ávila, Wali Jhonatan
- Pascual Cárdenas, Rony Emerzon
