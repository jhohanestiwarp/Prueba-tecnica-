# Reporte: CRUD de actividades

## Resumen

Esta fase implementa **exclusivamente** el CRUD de **actividades** asociadas a
proyectos en la aplicación EVM. Cada actividad pertenece a un único proyecto
mediante una relación `ManyToOne`. Se añadieron entidad, migración Flyway `V2`,
DTOs con validaciones, mapper, repositorio, servicio, controlador REST anidado,
excepción específica y su manejo global, además de pruebas unitarias y de
integración. **No** se implementaron indicadores EVM, dashboard, frontend ni
otras funcionalidades fuera de alcance.

## Estado inicial

- **Rama de trabajo:** `feature/activity-crud`.
- **Commit base de esta fase:** `eb63409` (incluye la base técnica y el CRUD de
  proyectos, con el módulo `project` y la migración `V1`).
- **Working tree:** limpio antes de comenzar.
- **Baseline de pruebas:** `clean test` en verde con 29 pruebas (9 unitarias de
  proyecto + 18 de integración de proyecto + 2 de la base técnica) antes de
  agregar el módulo de actividades.
- **Gradle:** se usó exclusivamente el Gradle Wrapper (`.\gradlew.bat`).

## Archivos creados

| Archivo | Propósito |
| ------- | --------- |
| `src/main/java/com/trycore/evm/activity/entity/Activity.java` | Entidad JPA `Activity`. |
| `src/main/java/com/trycore/evm/activity/dto/ActivityCreateRequest.java` | DTO de creación con validaciones. |
| `src/main/java/com/trycore/evm/activity/dto/ActivityUpdateRequest.java` | DTO de actualización con validaciones. |
| `src/main/java/com/trycore/evm/activity/dto/ActivityResponse.java` | DTO de respuesta. |
| `src/main/java/com/trycore/evm/activity/mapper/ActivityMapper.java` | Conversión DTO ↔ entidad. |
| `src/main/java/com/trycore/evm/activity/repository/ActivityRepository.java` | Acceso a datos (Spring Data JPA). |
| `src/main/java/com/trycore/evm/activity/exception/ActivityNotFoundException.java` | Excepción de dominio. |
| `src/main/java/com/trycore/evm/activity/service/ActivityService.java` | Lógica de negocio y transacciones. |
| `src/main/java/com/trycore/evm/activity/controller/ActivityController.java` | Endpoints REST anidados. |
| `src/main/resources/db/migration/V2__create_activities_table.sql` | Migración Flyway de la tabla `activities`. |
| `src/test/java/com/trycore/evm/activity/service/ActivityServiceTest.java` | Pruebas unitarias (Mockito). |
| `src/test/java/com/trycore/evm/activity/controller/ActivityControllerIntegrationTest.java` | Pruebas de integración (MockMvc + H2). |

## Archivos modificados

| Archivo | Cambio |
| ------- | ------ |
| `src/main/java/com/trycore/evm/shared/exception/GlobalExceptionHandler.java` | Manejador de `ActivityNotFoundException` → `404 ACTIVITY_NOT_FOUND`, conservando `PROJECT_NOT_FOUND` y los demás manejadores. |
| `README.md` | Documentación del modelo `Activity`, la relación con `Project`, los endpoints, ejemplos, validaciones, la migración `V2` y el estado del desarrollo. |
| `docs/ARCHITECTURE.md` | Documentación real del módulo `activity`, la relación `ManyToOne`, el flujo Controller→Service→Repository, el uso de DTO/mapper, la validación de pertenencia, el uso de `BigDecimal`, la razón de no almacenar métricas EVM y la estrategia `ON DELETE CASCADE`. |
| `AI_PROCESS.md` | Registro cronológico del Prompt 3 (texto verbatim), resultado y decisiones. |

## Entidad `Activity`

Campos (únicamente los solicitados):

| Campo | Tipo | Columna | Reglas |
| ----- | ---- | ------- | ------ |
| `id` | `Long` | `id` | IDENTITY generado por la base de datos. |
| `project` | `Project` | `project_id` | `@ManyToOne(fetch = LAZY, optional = false)`, obligatorio, no cambia en actualizaciones. |
| `name` | `String` | `name` | Obligatorio, máximo 120, se almacena sin espacios sobrantes. |
| `bac` | `BigDecimal` | `bac` | Obligatorio, `> 0`, `NUMERIC(19,2)`. |
| `plannedProgressPercentage` | `BigDecimal` | `planned_progress_percentage` | Obligatorio, `0.00`–`100.00`, `NUMERIC(5,2)`. |
| `actualProgressPercentage` | `BigDecimal` | `actual_progress_percentage` | Obligatorio, `0.00`–`100.00`, `NUMERIC(5,2)`. |
| `actualCost` | `BigDecimal` | `actual_cost` | Obligatorio, `>= 0`, `NUMERIC(19,2)`. |
| `createdAt` | `Instant` | `created_at` | Automático al crear, no actualizable, UTC. |
| `updatedAt` | `Instant` | `updated_at` | Automático al crear y en cada `@PreUpdate`, UTC. |

Las marcas de tiempo se administran con `@PrePersist` y `@PreUpdate`, siguiendo
el patrón de `Project`. No se usan `double`/`float` ni borrado lógico, y no se
almacenan campos EVM ni otros campos no solicitados.

## Relación con `Project`

- `@ManyToOne(fetch = FetchType.LAZY, optional = false)` con
  `@JoinColumn(name = "project_id", nullable = false)`.
- Sin cascadas JPA desde `Activity` hacia `Project`.
- Una actividad nunca cambia de proyecto durante una actualización (se preservan
  `id`, `project` y `createdAt`).
- No se añadió una colección de actividades dentro de `Project` (no era
  necesaria).

## DTOs y validaciones

- `ActivityCreateRequest` y `ActivityUpdateRequest` (records) reciben `name`,
  `bac`, `plannedProgressPercentage`, `actualProgressPercentage` y `actualCost`.
  **No** reciben `projectId` (proviene de la ruta).
- `ActivityResponse` expone `id`, `projectId`, `name`, `bac`,
  `plannedProgressPercentage`, `actualProgressPercentage`, `actualCost`,
  `createdAt`, `updatedAt`.

| Campo | Validaciones |
| ----- | ------------ |
| `name` | `@NotBlank`, `@Size(max = 120)`. |
| `bac` | `@NotNull`, `@DecimalMin("0.01")`, `@Digits(integer = 17, fraction = 2)`. |
| `plannedProgressPercentage` | `@NotNull`, `@DecimalMin("0.00")`, `@DecimalMax("100.00")`, `@Digits(integer = 3, fraction = 2)`. |
| `actualProgressPercentage` | `@NotNull`, `@DecimalMin("0.00")`, `@DecimalMax("100.00")`, `@Digits(integer = 3, fraction = 2)`. |
| `actualCost` | `@NotNull`, `@DecimalMin("0.00")`, `@Digits(integer = 17, fraction = 2)`. |

Los mensajes de validación son claros y consistentes; más de dos decimales
provocan un `400` (no se redondea de forma silenciosa).

## Mapper

`ActivityMapper` (componente de Spring, sin MapStruct):

- `Activity toEntity(ActivityCreateRequest request, Project project)`.
- `void updateEntity(ActivityUpdateRequest request, Activity activity)`.
- `ActivityResponse toResponse(Activity activity)` (usa
  `activity.getProject().getId()` para `projectId`).

Aplica `strip` al nombre; no modifica `id`, `project`, `createdAt` ni
`updatedAt`; no consulta repositorios, no maneja HTTP y no realiza cálculos EVM.

## Repositorio

`ActivityRepository extends JpaRepository<Activity, Long>` con únicamente:

- `List<Activity> findAllByProjectIdOrderByIdAsc(Long projectId)`.
- `Optional<Activity> findByIdAndProjectId(Long activityId, Long projectId)`.

## Servicio

`ActivityService` (clase concreta, inyección por constructor de
`ActivityRepository`, `ProjectRepository` y `ActivityMapper`):

- `create` (`@Transactional`): valida el proyecto (`ProjectNotFoundException` si
  no existe), lo asigna a la actividad, guarda y devuelve la respuesta.
- `findAll` (`@Transactional(readOnly = true)`): valida la existencia del
  proyecto, devuelve lista vacía si no tiene actividades y ordena por `id` asc.
- `findById` (`@Transactional(readOnly = true)`): usa `findByIdAndProjectId`;
  lanza `ActivityNotFoundException` si no existe o pertenece a otro proyecto.
- `update` (`@Transactional`): modifica la entidad existente, conserva `id`,
  `project` y `createdAt`, y usa `saveAndFlush` para que `@PreUpdate` se ejecute
  antes de construir la respuesta.
- `delete` (`@Transactional`): valida la pertenencia antes de eliminar.

No captura `Exception` de forma genérica, no realiza cálculos EVM ni añade reglas
de nombres únicos.

## Controlador

`ActivityController` con ruta base `/api/projects/{projectId}/activities`:

| Método | Ruta | Éxito | Error |
| ------ | ---- | ----- | ----- |
| `POST` | `/` | `201 Created` + `Location` | `400` / `404` proyecto |
| `GET` | `/` | `200 OK` (lista, posible vacía) | `404` proyecto |
| `GET` | `/{activityId}` | `200 OK` | `404` no encontrada |
| `PUT` | `/{activityId}` | `200 OK` | `400` / `404` |
| `DELETE` | `/{activityId}` | `204 No Content` | `404` no encontrada |

Usa `@Valid`; sólo emplea `ResponseEntity` para el header `Location` (POST) y el
estado `204` (DELETE). No contiene lógica de negocio ni accede a repositorios, y
nunca serializa la entidad JPA.

## `ActivityNotFoundException`

Recibe `projectId` y `activityId` y produce el mensaje
`Activity with id 10 was not found in project 3`. `GlobalExceptionHandler` la
traduce a `404` con `error = ACTIVITY_NOT_FOUND`, `message`, `path`, `timestamp`
y `validationErrors` nulo, conservando el manejo existente de `PROJECT_NOT_FOUND`
y de los demás errores. No se exponen stack traces.

## Migración `V2`

`src/main/resources/db/migration/V2__create_activities_table.sql` crea la tabla
`activities` (compatible con PostgreSQL y H2 en modo PostgreSQL). No modifica
`V1`, no usa `schema.sql`/`data.sql` ni inserta datos de prueba, y se mantiene
`spring.jpa.hibernate.ddl-auto = validate`.

Restricciones definidas:

- Llave foránea `project_id → projects(id)` con `ON DELETE CASCADE`.
- Índice `idx_activities_project_id` sobre `project_id`.
- `CHECK (bac > 0)`.
- `CHECK (planned_progress_percentage BETWEEN 0 AND 100)`.
- `CHECK (actual_progress_percentage BETWEEN 0 AND 100)`.
- `CHECK (actual_cost >= 0)`.

## Uso de `BigDecimal`

Todos los importes y porcentajes usan `BigDecimal` (nunca `double`/`float`). Las
comparaciones en las pruebas usan `compareTo` / `isEqualByComparingTo`, y los
valores con más de dos decimales fallan la validación en lugar de redondearse.

## Pruebas

### Unitarias — `ActivityServiceTest` (Mockito, sin Spring)

15 casos que cubren: creación en proyecto existente, asignación del proyecto a la
actividad, creación cuando el proyecto no existe (sin guardar), `findAll`,
`findAll` vacío, `findAll` con proyecto inexistente, `findById` existente,
inexistente y de otro proyecto, `update` (conserva `id`/`project`/`createdAt`,
usa `saveAndFlush`), `update` inexistente (sin guardar), `delete` existente,
`delete` inexistente y `delete` de otro proyecto (sin eliminar). Se verifican las
interacciones con **ambos** repositorios.

### Integración — `ActivityControllerIntegrationTest` (`@SpringBootTest` + `MockMvc` + H2)

32 casos que cubren: `POST` `201` con `Location`, cuerpo y `projectId`; `POST`
`404` con proyecto inexistente; validaciones `400` (nombre en blanco, sólo
espacios, > 120; `bac` nulo/cero/negativo/con más de 2 decimales; porcentajes
< 0 y > 100; `actualCost` nulo/negativo); contrato de error `400`; `GET` lista
(`200`, vacía, `404` proyecto); `GET` actividad (`200`, `404` con contrato,
`404` de otro proyecto); `PUT` (`200`, preserva `id`/`projectId`/`createdAt` y
cambia `updatedAt` en JSON y en base de datos, `404`, `404` de otro proyecto,
`400`); `DELETE` (`204` y elimina, `404`, `404` de otro proyecto); exposición de
sólo los campos del DTO; y el borrado en cascada de actividades al eliminar el
proyecto (`ON DELETE CASCADE`). Las pruebas son independientes del orden;
`@BeforeEach` limpia primero actividades y luego proyectos.

## Resultado de la validación

- **`.\gradlew.bat clean test`** → `BUILD SUCCESSFUL`.
- **`.\gradlew.bat clean build`** → `BUILD SUCCESSFUL`.
- **Total de pruebas:** 76, todas exitosas (0 fallidas, 0 con error, 0 omitidas).
  - `ActivityControllerIntegrationTest`: 32.
  - `ActivityServiceTest`: 15.
  - `ProjectControllerIntegrationTest`: 18.
  - `ProjectServiceTest`: 9.
  - `ActuatorHealthTest`: 1.
  - `EvmManagementApplicationTests`: 1.

## Validación con PostgreSQL

La validación contra PostgreSQL real quedó **pendiente**: el daemon de Docker no
estaba disponible al ejecutar esta fase, por lo que no fue posible levantar la
base con `docker compose up -d`. La fase se validó con H2 en modo PostgreSQL
(perfil `test`), donde Flyway aplica las migraciones `V1` y `V2` e Hibernate
valida el esquema (`ddl-auto = validate`). No se fabricaron resultados de
PostgreSQL; la migración `V2` se escribió con sintaxis compatible con PostgreSQL
y H2 en modo PostgreSQL.

## Problemas, soluciones y decisiones

- **Métricas EVM no almacenadas:** la actividad guarda sólo los insumos; los
  indicadores (PV, EV, CV, SV, CPI, SPI, EAC, VAC) se calcularán en el módulo
  `evm` en una fase posterior, evitando datos redundantes.
- **Cascada de borrado en la base de datos:** se usó `ON DELETE CASCADE` en la
  llave foránea en lugar de cascadas JPA, manteniendo `Activity` desacoplada del
  ciclo de vida de `Project` en el código.
- **Pertenencia actividad–proyecto:** las operaciones sobre una actividad usan
  `findByIdAndProjectId`, garantizando que una actividad de otro proyecto se
  reporte como `404 ACTIVITY_NOT_FOUND` y nunca se filtre ni se modifique.
- **`saveAndFlush` en `update`:** fuerza la ejecución de `@PreUpdate` antes de
  construir la respuesta, de modo que el `updatedAt` retornado sea el nuevo.

## Funcionalidades no implementadas (fuera de alcance)

No se implementaron `EvmCalculator`, cálculos PV/EV/CV/SV/CPI/SPI/EAC/VAC,
indicadores consolidados, dashboard, frontend, autenticación, Spring Security,
Swagger/OpenAPI, JaCoCo ni microservicios.

## Siguiente paso

Queda pendiente para una fase posterior el diseño e implementación del cálculo
de indicadores EVM (módulo `evm`) a partir de los insumos almacenados en las
actividades. Esta fase no continúa automáticamente con otra.
