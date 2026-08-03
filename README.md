# evm-management

Sistema de gestión de proyectos con indicadores **Earned Value Management (EVM)**.

## Objetivo general

Proveer una plataforma para planificar proyectos y sus actividades y calcular
indicadores EVM (PV, EV, AC, CV, SV, CPI, SPI, EAC, VAC) que permitan
monitorear el desempeño en costo y cronograma.

> **Estado actual — backend completado.** El backend incluye CRUD de proyectos,
> CRUD de actividades, motor de cálculo EVM (BigDecimal, sin double/float),
> dashboard consolidado, documentación OpenAPI (Swagger UI) y cobertura ≥ 80 %
> en todas las capas de lógica de negocio.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.1.0 (Spring Web MVC, Spring Data JPA, Validation, Actuator)
- PostgreSQL 17 (runtime) / H2 (solo pruebas, en modo compatible PostgreSQL)
- Flyway (migraciones versionadas)
- springdoc-openapi 3.1.0 (Swagger UI)
- JaCoCo 0.8.13 (cobertura de pruebas)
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

## Swagger UI

Con el backend en ejecución, visita:

```
http://localhost:8080/swagger-ui/index.html
```

O la especificación OpenAPI JSON en:

```
http://localhost:8080/v3/api-docs
```

## Cómo ejecutar las pruebas

```powershell
.\gradlew.bat clean test
```

Las pruebas usan H2 en memoria (perfil `test`) y **no** dependen de una base
PostgreSQL externa. Flyway aplica las migraciones `V1` y `V2` y Hibernate valida
el esquema durante las pruebas. Total: **102 pruebas**, 0 fallos.

## Cómo generar el reporte de cobertura

```powershell
.\gradlew.bat clean build
```

Genera HTML en `build/reports/jacoco/test/html/index.html`.
Cobertura de líneas en capas de negocio: **100 %** (mínimo exigido: 80 %).

## Fórmulas EVM

Todas las fórmulas usan **únicamente** `BigDecimal` (escala interna 12 decimales,
redondeo `HALF_UP`). Los valores monetarios se redondean a 2 decimales; los
índices (CPI, SPI) a 4 decimales.

| Indicador | Fórmula                         |
| --------- | ------------------------------- |
| PV        | `BAC × plannedProgress / 100`   |
| EV        | `BAC × actualProgress / 100`    |
| CV        | `EV − AC`                       |
| SV        | `EV − PV`                       |
| CPI       | `EV / AC` (4 dec)               |
| SPI       | `EV / PV` (4 dec)               |
| EAC       | `BAC / CPI` (2 dec)             |
| VAC       | `BAC − EAC` (2 dec)             |

## Casos borde

| Situación                    | Efecto                                                       |
| ---------------------------- | ------------------------------------------------------------ |
| `AC = 0`                     | `CPI = null`, `costStatus = NOT_EVALUABLE`, `EAC = null`, `VAC = null` |
| `PV = 0`                     | `SPI = null`, `scheduleStatus = NOT_EVALUABLE`               |
| `EV = 0, AC > 0`             | `CPI = 0.0000`, `EAC = null`, `VAC = null` (protección división por cero) |
| Sin actividades              | `bac/pv/ev/ac/cv/sv = 0`, índices `null`, estados `NO_DATA` |
| Consolidación                | Se suman `BAC`, `PV`, `EV`, `AC` y luego se derivan los índices (**nunca** se promedian CPI/SPI) |

## Ejemplo con 3 actividades

Dadas:

| Actividad | BAC    | plannedProgress | actualProgress | AC     |
| --------- | ------ | --------------- | -------------- | ------ |
| Design    | 1000   | 50 %            | 50 %           | 400    |
| Build     | 2000   | 25 %            | 20 %           | 500    |
| Test      | 500    | 100 %           | 80 %           | 300    |

Consolidado:

| Métrica | Valor   |
| ------- | ------- |
| BAC     | 3500.00 |
| PV      | 1500.00 |
| EV      | 1300.00 |
| AC      | 1200.00 |
| CV      | 100.00  |
| SV      | -200.00 |
| CPI     | 1.0833  |
| SPI     | 0.8667  |
| EAC     | 3230.77 |
| VAC     | 269.23  |
| costStatus | UNDER_BUDGET |
| scheduleStatus | BEHIND_SCHEDULE |

## Endpoints completos

### Proyectos

| Método   | Ruta                 | Descripción              |
| -------- | -------------------- | ------------------------ |
| `POST`   | `/api/projects`      | Crear proyecto            |
| `GET`    | `/api/projects`      | Listar proyectos          |
| `GET`    | `/api/projects/{id}` | Obtener proyecto por id   |
| `PUT`    | `/api/projects/{id}` | Actualizar proyecto       |
| `DELETE` | `/api/projects/{id}` | Eliminar proyecto         |

### Actividades

| Método   | Ruta                                                | Descripción                    |
| -------- | --------------------------------------------------- | ------------------------------ |
| `POST`   | `/api/projects/{projectId}/activities`              | Crear actividad                |
| `GET`    | `/api/projects/{projectId}/activities`              | Listar actividades del proyecto |
| `GET`    | `/api/projects/{projectId}/activities/{activityId}` | Obtener actividad por id        |
| `PUT`    | `/api/projects/{projectId}/activities/{activityId}` | Actualizar actividad            |
| `DELETE` | `/api/projects/{projectId}/activities/{activityId}` | Eliminar actividad              |

### Dashboard EVM

| Método | Ruta                                    | Descripción                             |
| ------ | --------------------------------------- | --------------------------------------- |
| `GET`  | `/api/projects/{projectId}/dashboard`   | Métricas EVM consolidadas del proyecto  |

## Estado actual del desarrollo

- [x] Configuración e infraestructura base del backend.
- [x] Manejo global de errores REST.
- [x] Configuración de PostgreSQL, Flyway y Actuator.
- [x] CRUD de proyectos.
- [x] CRUD de actividades.
- [x] Motor de cálculo EVM (BigDecimal, casos borde, estados).
- [x] Dashboard consolidado por proyecto.
- [x] Documentación OpenAPI / Swagger UI.
- [x] Cobertura de pruebas ≥ 80 % con JaCoCo.
- [ ] Frontend.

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
