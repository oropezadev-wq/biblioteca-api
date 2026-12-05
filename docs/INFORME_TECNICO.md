# Informe Técnico – API de Gestión de Bibliotecas Universitarias

**Curso:** _____  **Docente:** _____  **Integrantes:** _____, _____, _____
**Repositorio:** https://github.com/<usuario>/biblioteca-api  _(dar acceso de lectura al docente)_

## 1. Descripción del sistema
API RESTful desarrollada con Java 17 y Spring Boot 3 que permite gestionar el catálogo de libros, cuentas de usuario, préstamos y devoluciones de una biblioteca universitaria. Los datos se almacenan en PostgreSQL mediante JPA/Hibernate y el acceso se protege con JWT sin estado y roles `ADMIN` y `USUARIO`.

**Arquitectura en capas:** Controller → Service → Repository → PostgreSQL, con DTOs validados (Bean Validation), seguridad por filtro JWT y manejo global de excepciones.

**Roles:**
- **ADMIN:** agrega/edita/elimina libros, registra préstamos y devoluciones, gestiona usuarios.
- **USUARIO:** consulta el catálogo y su propio historial de préstamos.

## 2. Diagrama de entidades
```mermaid
erDiagram
    USUARIOS ||--o{ PRESTAMOS : realiza
    LIBROS   ||--o{ PRESTAMOS : "es prestado en"
    USUARIOS }o--o{ ROLES : tiene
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
Tabla intermedia **usuario_roles** (usuario_id, rol_id) para la relación muchos a muchos.

## 3. Seguridad
1. `POST /api/auth/login` valida credenciales (BCrypt) y devuelve un JWT firmado con HS256 que incluye el email y los roles.
2. `JwtAuthenticationFilter` valida el token en cada petición (sin sesión, `STATELESS`).
3. Las restricciones se aplican con `@PreAuthorize("hasRole('ADMIN')")` en los controladores.
4. Respuestas 401 y 403 en formato JSON uniforme.

## 4. Endpoints
Ver tabla en el README y Swagger UI en `/swagger-ui.html`.

## 5. Evidencias de pruebas en Postman
> Insertar capturas de pantalla de la colección `postman/Biblioteca-API.postman_collection.json` ejecutada (Collection Runner) y de los casos:

| # | Caso | Resultado esperado | Captura |
|---|---|---|---|
| 1 | Login ADMIN | 200 + token | _pegar_ |
| 2 | Registro USUARIO | 201 | _pegar_ |
| 3 | USUARIO crea libro | 403 | _pegar_ |
| 4 | ADMIN crea libro | 201 | _pegar_ |
| 5 | ISBN duplicado | 409 | _pegar_ |
| 6 | Catálogo sin token | 401 | _pegar_ |
| 7 | ADMIN registra préstamo | 201 | _pegar_ |
| 8 | USUARIO ve su historial | 200 | _pegar_ |
| 9 | USUARIO lista todos los préstamos | 403 | _pegar_ |
| 10 | ADMIN registra devolución | 200 | _pegar_ |
| 11 | Devolución repetida | 409 | _pegar_ |
| 12 | Registro con datos inválidos | 400 | _pegar_ |

## 6. Conclusiones
_Completar: aprendizajes, dificultades y mejoras futuras (multas por retraso, reservas, pruebas automatizadas, refresh tokens)._
