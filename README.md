# evm-management

Sistema de gestión de proyectos con indicadores **Earned Value Management (EVM)**.

## Objetivo general

Proveer una plataforma para planificar proyectos y sus actividades y calcular
indicadores EVM (PV, EV, AC, CV, SV, CPI, SPI, EAC, ETC, VAC, entre otros) que
permitan monitorear el desempeño en costo y cronograma.

> **Estado actual:** además de la **base técnica** del backend, ya están
> implementados el **CRUD de proyectos** (entidad `Project`, migración Flyway
> `V1`) y el **CRUD de actividades** asociadas a proyectos (entidad `Activity`,
> relación `ManyToOne`, migración Flyway `V2`), ambos con endpoints REST,
> validaciones y manejo de errores. El resto del dominio funcional (cálculo de
> indicadores EVM, dashboard y frontend) **todavía no está implementado**.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.1.0 (Spring Web MVC, Spring Data JPA, Validation, Actuator)
- PostgreSQL 17 (runtime) / H2 (solo pruebas, en modo compatible PostgreSQL)
- Flyway (migraciones versionadas)
- Lombok
- Gradle (Gradle Wrapper 9.5.1)
- Docker Compose (PostgreSQL local)

## Requisitos locales

- JDK 21
- Docker y Docker Compose (para PostgreSQL local)
- No es necesario instalar Gradle: usa el wrapper incluido.

## Variables de entorno

Copia `.env.example` a `.env` y ajusta los valores. **No** subas `.env` al
repositorio.

| Variable            | Descripción                     | Valor por defecto     |
| ------------------- | ------------------------------- | --------------------- |
| `POSTGRES_DB`       | Nombre de la base de datos      | `evm_management`      |
| `POSTGRES_USER`     | Usuario de PostgreSQL           | `evm_user`            |
| `POSTGRES_PASSWORD` | Contraseña de PostgreSQL        | `change_me_local_dev` |
| `POSTGRES_HOST`     | Host de PostgreSQL              | `localhost`           |
| `POSTGRES_PORT`     | Puerto de PostgreSQL            | `5432`                |

## Cómo ejecutar PostgreSQL

```bash
docker compose up -d
```

Esto levanta PostgreSQL en el puerto `5432` con un volumen persistente y un
healthcheck.

## Cómo ejecutar el backend

Windows (PowerShell):

```powershell
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
./gradlew bootRun
```

El backend queda disponible en `http://localhost:8080`.

Health check:

```
GET http://localhost:8080/actuator/health
```

## Cómo ejecutar las pruebas

Windows (PowerShell):

```powershell
.\gradlew.bat clean test
```

Linux/macOS:

```bash
./gradlew clean test
```

Las pruebas usan H2 en memoria (perfil `test`) y **no** dependen de una base
PostgreSQL externa. Flyway aplica las migraciones `V1` y `V2` y Hibernate valida
el esquema durante las pruebas.

## CRUD de proyectos

Esta fase implementa la gestión de proyectos.

### Modelo `Project`

| Campo         | Tipo        | Reglas                                                    |
| ------------- | ----------- | --------------------------------------------------------- |
| `id`          | `Long`      | Generado por la base de datos (IDENTITY).                 |
| `name`        | `String`    | Obligatorio, máximo 120 caracteres, se almacena sin espacios sobrantes. |
| `description` | `String`    | Opcional, máximo 1000 caracteres.                         |
| `cutOffDate`  | `LocalDate` | Obligatoria (pasada, presente o futura).                  |
| `createdAt`   | `Instant`   | Generado al crear, no actualizable, almacenado en UTC.    |
| `updatedAt`   | `Instant`   | Generado al crear y actualizado en cada modificación (UTC). |

`createdAt` y `updatedAt` no se reciben desde el cliente; los administra la
entidad mediante `@PrePersist` y `@PreUpdate`.

### Endpoints

| Método   | Ruta                 | Descripción             | Éxito                         | Error                 |
| -------- | -------------------- | ----------------------- | ----------------------------- | --------------------- |
| `POST`   | `/api/projects`      | Crea un proyecto        | `201 Created` + header `Location` | `400` validación  |
| `GET`    | `/api/projects`      | Lista todos             | `200 OK` (lista, posible vacía) | —                   |
| `GET`    | `/api/projects/{id}` | Obtiene uno por id      | `200 OK`                      | `404` no encontrado   |
| `PUT`    | `/api/projects/{id}` | Actualiza (completa)    | `200 OK`                      | `400` / `404`         |
| `DELETE` | `/api/projects/{id}` | Elimina                 | `204 No Content`              | `404` no encontrado   |

### Ejemplo de request (crear)

```http
POST /api/projects
Content-Type: application/json

{
  "name": "EVM Pilot",
  "description": "Proyecto piloto para indicadores EVM",
  "cutOffDate": "2026-06-30"
}
```

### Ejemplo de response (201 Created)

```http
HTTP/1.1 201 Created
Location: /api/projects/1
Content-Type: application/json

{
  "id": 1,
  "name": "EVM Pilot",
  "description": "Proyecto piloto para indicadores EVM",
  "cutOffDate": "2026-06-30",
  "createdAt": "2026-06-01T12:00:00Z",
  "updatedAt": "2026-06-01T12:00:00Z"
}
```

### Ejemplo de error de validación (400 Bad Request)

```json
{
  "timestamp": "2026-06-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/projects",
  "validationErrors": {
    "name": "Project name is required",
    "cutOffDate": "Cut-off date is required"
  }
}
```

### Ejemplo de error no encontrado (404 Not Found)

```json
{
  "timestamp": "2026-06-01T12:00:00Z",
  "status": 404,
  "error": "PROJECT_NOT_FOUND",
  "message": "Project with id 25 was not found",
  "path": "/api/projects/25"
}
```

### Migración `V1`

La migración `src/main/resources/db/migration/V1__create_projects_table.sql`
crea la tabla `projects` (compatible con PostgreSQL y H2 en modo PostgreSQL).
No inserta datos de prueba. `spring.jpa.hibernate.ddl-auto` se mantiene en
`validate`.

## CRUD de actividades

Esta fase implementa la gestión de **actividades** asociadas a un proyecto. Cada
actividad pertenece a un único proyecto mediante una relación `ManyToOne`; el
proyecto es el propietario de sus actividades y una actividad nunca cambia de
proyecto durante su ciclo de vida.

### Modelo `Activity`

| Campo                       | Tipo         | Reglas                                                                 |
| --------------------------- | ------------ | ---------------------------------------------------------------------- |
| `id`                        | `Long`       | Generado por la base de datos (IDENTITY).                              |
| `project`                   | `Project`    | Obligatorio, relación `ManyToOne` (columna `project_id`). No cambia en actualizaciones. |
| `name`                      | `String`     | Obligatorio, máximo 120 caracteres, se almacena sin espacios sobrantes. |
| `bac`                       | `BigDecimal` | Obligatorio, mayor que `0`, precisión `19,2` (Budget At Completion).   |
| `plannedProgressPercentage` | `BigDecimal` | Obligatorio, entre `0.00` y `100.00`, precisión `5,2`.                 |
| `actualProgressPercentage`  | `BigDecimal` | Obligatorio, entre `0.00` y `100.00`, precisión `5,2`.                 |
| `actualCost`                | `BigDecimal` | Obligatorio, mayor o igual a `0`, precisión `19,2`.                    |
| `createdAt`                 | `Instant`    | Generado al crear, no actualizable, almacenado en UTC.                 |
| `updatedAt`                 | `Instant`    | Generado al crear y actualizado en cada modificación (UTC).            |

Todos los valores monetarios y porcentajes usan `BigDecimal` para preservar la
precisión decimal. `projectId` **no** se recibe en el cuerpo de la petición: se
toma de la ruta. `createdAt` y `updatedAt` los administra la entidad mediante
`@PrePersist` y `@PreUpdate`.

> Esta fase implementa **exclusivamente** el almacenamiento y la gestión de las
> actividades. Los indicadores EVM (PV, EV, CV, SV, CPI, SPI, EAC, VAC, etc.)
> **no** se calculan ni se almacenan todavía.

### Endpoints

| Método   | Ruta                                                | Descripción                     | Éxito                             | Error                 |
| -------- | --------------------------------------------------- | ------------------------------- | --------------------------------- | --------------------- |
| `POST`   | `/api/projects/{projectId}/activities`              | Crea una actividad              | `201 Created` + header `Location` | `400` / `404` proyecto |
| `GET`    | `/api/projects/{projectId}/activities`              | Lista las actividades del proyecto | `200 OK` (lista, posible vacía) | `404` proyecto        |
| `GET`    | `/api/projects/{projectId}/activities/{activityId}` | Obtiene una actividad por id    | `200 OK`                          | `404` no encontrada   |
| `PUT`    | `/api/projects/{projectId}/activities/{activityId}` | Actualiza (completa)            | `200 OK`                          | `400` / `404`         |
| `DELETE` | `/api/projects/{projectId}/activities/{activityId}` | Elimina                         | `204 No Content`                  | `404` no encontrada   |

Si la actividad no pertenece al `projectId` indicado, la API responde
`404 ACTIVITY_NOT_FOUND`.

### Ejemplo de request (crear)

```http
POST /api/projects/1/activities
Content-Type: application/json

{
  "name": "Cimentación",
  "bac": 1000.00,
  "plannedProgressPercentage": 40.00,
  "actualProgressPercentage": 25.00,
  "actualCost": 300.00
}
```

### Ejemplo de response (201 Created)

```http
HTTP/1.1 201 Created
Location: /api/projects/1/activities/1
Content-Type: application/json

{
  "id": 1,
  "projectId": 1,
  "name": "Cimentación",
  "bac": 1000.00,
  "plannedProgressPercentage": 40.00,
  "actualProgressPercentage": 25.00,
  "actualCost": 300.00,
  "createdAt": "2026-06-01T12:00:00Z",
  "updatedAt": "2026-06-01T12:00:00Z"
}
```

### Ejemplo de error de validación (400 Bad Request)

```json
{
  "timestamp": "2026-06-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/projects/1/activities",
  "validationErrors": {
    "name": "Activity name is required",
    "bac": "BAC must be greater than zero"
  }
}
```

### Ejemplo de error no encontrado (404 Not Found)

```json
{
  "timestamp": "2026-06-01T12:00:00Z",
  "status": 404,
  "error": "ACTIVITY_NOT_FOUND",
  "message": "Activity with id 10 was not found in project 3",
  "path": "/api/projects/3/activities/10"
}
```

### Migración `V2`

La migración `src/main/resources/db/migration/V2__create_activities_table.sql`
crea la tabla `activities` (compatible con PostgreSQL y H2 en modo PostgreSQL).
Define la llave foránea `project_id` hacia `projects(id)` con `ON DELETE CASCADE`
(al eliminar un proyecto se eliminan sus actividades), un índice sobre
`project_id` y restricciones `CHECK` que replican las validaciones (`bac > 0`,
porcentajes entre `0` y `100`, `actual_cost >= 0`). No inserta datos de prueba.
`spring.jpa.hibernate.ddl-auto` se mantiene en `validate`.

## Estructura prevista

La arquitectura objetivo (monolito modular por funcionalidad) se documenta en
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). En esta fase solo existen las
clases compartidas mínimas necesarias para que la base compile y arranque.

## Estado actual del desarrollo

- [x] Configuración e infraestructura base del backend.
- [x] Manejo global de errores REST.
- [x] Configuración de PostgreSQL, Flyway y Actuator.
- [x] CRUD de proyectos.
- [x] CRUD de actividades.
- [ ] Cálculo de indicadores EVM.
- [ ] Dashboard.
- [ ] Frontend.
