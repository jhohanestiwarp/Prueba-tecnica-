# Arquitectura

## Enfoque: monolito modular

La solución es un **monolito modular** organizado **por funcionalidad**
(feature-based), no por capas técnicas globales. Cada módulo agrupa todo lo que
necesita para su funcionalidad (controller, service, repository, mapper, entity,
dto), lo que mantiene alta cohesión y bajo acoplamiento entre módulos.

## Estructura objetivo

```
src/main/java/com/trycore/evm/
├── project/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
├── activity/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── mapper/
│   ├── repository/
│   └── service/
├── evm/
│   ├── calculator/
│   ├── dto/
│   ├── model/
│   └── service/
├── dashboard/
│   ├── controller/
│   ├── dto/
│   └── service/
└── shared/
    ├── config/
    ├── exception/
    ├── response/
    └── validation/
```

> En esta fase, además de las clases compartidas (`shared/exception`,
> `shared/response`), están completamente poblados los módulos `project` y
> `activity`. Las carpetas `evm` y `dashboard` siguen representando la estructura
> objetivo y se irán poblando con cada módulo funcional. No se crean clases
> vacías ni marcadores de carpeta.

## Módulo `project` (implementado)

Estructura real del módulo:

```
src/main/java/com/trycore/evm/project/
├── controller/
│   └── ProjectController.java
├── dto/
│   ├── ProjectCreateRequest.java
│   ├── ProjectUpdateRequest.java
│   └── ProjectResponse.java
├── entity/
│   └── Project.java
├── exception/
│   └── ProjectNotFoundException.java
├── mapper/
│   └── ProjectMapper.java
├── repository/
│   └── ProjectRepository.java
└── service/
    └── ProjectService.java
```

### Flujo Controller → Service → Repository

1. **`ProjectController`** expone `/api/projects`, valida la entrada con `@Valid`
   y delega en `ProjectService`. Usa `ResponseEntity` solo cuando necesita fijar
   el header `Location` (POST) o un estado explícito (`204` en DELETE). No
   accede al repositorio ni contiene reglas de negocio.
2. **`ProjectService`** concentra la lógica y las reglas transaccionales
   (`@Transactional` en escritura, `@Transactional(readOnly = true)` en lectura).
   Recupera entidades vía `ProjectRepository`, delega el mapeo en
   `ProjectMapper` y lanza `ProjectNotFoundException` cuando un id no existe.
3. **`ProjectRepository`** extiende `JpaRepository<Project, Long>` sin consultas
   adicionales.

### Uso de DTO y responsabilidad del mapper

- La API expone únicamente DTOs (`ProjectCreateRequest`, `ProjectUpdateRequest`,
  `ProjectResponse`); la entidad JPA nunca se serializa hacia el cliente.
- **`ProjectMapper`** (componente de Spring) traduce entre DTO y entidad:
  `toEntity`, `updateEntity` y `toResponse`. Aplica `trim` a `name` y
  `description`, no consulta repositorios, no contiene lógica HTTP, no asigna
  `id` y no modifica `createdAt` ni `updatedAt`.

### Persistencia y administración de `createdAt` / `updatedAt`

- `Project` administra sus marcas de tiempo con `@PrePersist` (fija `createdAt`
  y `updatedAt`) y `@PreUpdate` (actualiza `updatedAt`), almacenadas en UTC.
- El esquema lo crea Flyway (`V1__create_projects_table.sql`); Hibernate opera
  en modo `validate` y no genera ni altera tablas.

### Manejo de `ProjectNotFoundException`

- La lanza `ProjectService` cuando un id no existe. `GlobalExceptionHandler`
  (en `shared/exception`) la traduce a `404` con `error = PROJECT_NOT_FOUND` y
  el mensaje de la excepción, sin exponer stack traces ni detalles internos.

### Dependencias entre paquetes

- `project.controller` → `project.service`, `project.dto`.
- `project.service` → `project.repository`, `project.mapper`, `project.entity`,
  `project.dto`, `project.exception`.
- `project.mapper` → `project.entity`, `project.dto`.
- `shared.exception.GlobalExceptionHandler` → `project.exception` (para traducir
  `ProjectNotFoundException` al contrato REST común).

## Módulo `activity` (implementado)

Estructura real del módulo:

```
src/main/java/com/trycore/evm/activity/
├── controller/
│   └── ActivityController.java
├── dto/
│   ├── ActivityCreateRequest.java
│   ├── ActivityUpdateRequest.java
│   └── ActivityResponse.java
├── entity/
│   └── Activity.java
├── exception/
│   └── ActivityNotFoundException.java
├── mapper/
│   └── ActivityMapper.java
├── repository/
│   └── ActivityRepository.java
└── service/
    └── ActivityService.java
```

### Relación `Activity` → `Project` (`ManyToOne`)

- Una actividad pertenece a un único proyecto mediante `@ManyToOne(optional =
  false)` con `@JoinColumn(name = "project_id")` y carga perezosa (`LAZY`).
- El proyecto es el propietario conceptual de sus actividades. Una actividad
  **no** cambia de proyecto durante su ciclo de vida: en las actualizaciones se
  preservan `id`, `project` y `createdAt`.
- No existe cascada JPA desde `Activity` hacia `Project`; la creación de una
  actividad exige un proyecto ya existente.
- Todas las rutas son anidadas bajo el proyecto
  (`/api/projects/{projectId}/activities`), lo que refuerza la pertenencia.

### Flujo Controller → Service → Repository

1. **`ActivityController`** expone `/api/projects/{projectId}/activities`, valida
   la entrada con `@Valid` y delega en `ActivityService`. Usa `ResponseEntity`
   solo para fijar el header `Location` (POST) o un estado explícito (`204` en
   DELETE). No accede a repositorios ni contiene reglas de negocio.
2. **`ActivityService`** concentra la lógica y las reglas transaccionales.
   Inyecta `ProjectRepository` (para validar la existencia del proyecto) y
   `ActivityRepository`. Lanza `ProjectNotFoundException` cuando el proyecto no
   existe (crear/listar) y `ActivityNotFoundException` cuando la actividad no
   existe o no pertenece al proyecto indicado.
3. **`ActivityRepository`** extiende `JpaRepository<Activity, Long>` y añade
   solo dos consultas derivadas: `findAllByProjectIdOrderByIdAsc` y
   `findByIdAndProjectId`, que garantizan que las operaciones queden acotadas al
   proyecto de la ruta.

### Validación de pertenencia actividad–proyecto

- Consultar, actualizar o eliminar una actividad usa
  `findByIdAndProjectId(activityId, projectId)`. Si la actividad no existe o
  pertenece a otro proyecto, se responde `404 ACTIVITY_NOT_FOUND`; nunca se
  filtra ni se modifica la actividad de otro proyecto.
- Crear y listar validan primero la existencia del proyecto; si no existe, se
  responde `404 PROJECT_NOT_FOUND`.

### Uso de DTO y responsabilidad del mapper

- La API expone únicamente DTOs (`ActivityCreateRequest`,
  `ActivityUpdateRequest`, `ActivityResponse`); la entidad JPA nunca se
  serializa. `projectId` se expone en `ActivityResponse` pero **no** se recibe
  en el cuerpo: proviene de la ruta.
- **`ActivityMapper`** traduce entre DTO y entidad (`toEntity`, `updateEntity`,
  `toResponse`), aplica `trim` a `name`, obtiene `projectId` desde
  `activity.getProject().getId()`, no consulta repositorios, no contiene lógica
  HTTP, no asigna `id` y no modifica `project`, `createdAt` ni `updatedAt`.

### Uso de `BigDecimal`

- `bac`, `plannedProgressPercentage`, `actualProgressPercentage` y `actualCost`
  usan `BigDecimal` (nunca `double`/`float`) para preservar la precisión
  monetaria y porcentual. Las validaciones (`@DecimalMin`, `@DecimalMax`,
  `@Digits`) rechazan valores fuera de rango o con más de dos decimales, y en
  las pruebas las comparaciones usan `compareTo` / `isEqualByComparingTo`.

### Por qué no se almacenan métricas EVM

- La actividad guarda únicamente los **insumos** (`bac`, porcentajes de avance
  planificado y real, costo real). Los indicadores EVM (PV, EV, CV, SV, CPI,
  SPI, EAC, VAC, etc.) son **valores derivados**: se calcularán a demanda en el
  módulo `evm` en una fase posterior. Almacenarlos ahora introduciría datos
  redundantes y riesgo de inconsistencia. Esta fase implementa exclusivamente el
  CRUD de actividades.

### Estrategia `ON DELETE CASCADE`

- La migración `V2` define la llave foránea `project_id` con `ON DELETE CASCADE`:
  al eliminar un proyecto, la base de datos elimina automáticamente sus
  actividades, evitando registros huérfanos. La cascada se resuelve en la base
  de datos (no vía JPA), lo que mantiene la entidad `Activity` desacoplada del
  ciclo de vida de `Project` en el código.

### Manejo de `ActivityNotFoundException`

- La lanza `ActivityService` cuando una actividad no existe o no pertenece al
  proyecto. `GlobalExceptionHandler` la traduce a `404` con
  `error = ACTIVITY_NOT_FOUND` y el mensaje de la excepción, conservando el
  manejo existente de `PROJECT_NOT_FOUND`.

### Dependencias entre paquetes del módulo

- `activity.controller` → `activity.service`, `activity.dto`.
- `activity.service` → `activity.repository`, `activity.mapper`,
  `activity.entity`, `activity.dto`, `activity.exception`, `project.repository`,
  `project.entity`, `project.exception`.
- `activity.mapper` → `activity.entity`, `activity.dto`, `project.entity`.
- `shared.exception.GlobalExceptionHandler` → `activity.exception` (para
  traducir `ActivityNotFoundException` al contrato REST común).

## Responsabilidad de cada componente

- **controller**: expone endpoints REST, valida la entrada (`@Valid`) y delega
  en el service. No contiene lógica de negocio.
- **service**: contiene la lógica de negocio y las reglas transaccionales.
  Orquesta repositorios y mappers.
- **repository**: acceso a datos mediante Spring Data JPA.
- **mapper**: conversión entre entidades y DTOs.
- **entity**: modelo persistente mapeado a tablas de base de datos.
- **dto**: objetos de transferencia hacia/desde la capa web; aíslan el modelo
  de dominio del contrato público de la API.

## Spring MVC + JPA en lugar de WebFlux + R2DBC

Se eligió el stack **imperativo** (Spring Web MVC + Spring Data JPA sobre
Hibernate) porque:

- La carga de trabajo es CRUD y de cálculo de indicadores, sin necesidad de
  streaming reactivo ni de contrapresión.
- El modelo de programación bloqueante es más simple de razonar, depurar y
  probar para el equipo.
- El ecosistema de JPA/Hibernate y Flyway es maduro para modelos relacionales
  como el de proyectos y actividades.
- No hay un requisito de altísima concurrencia con recursos muy limitados que
  justifique el modelo reactivo (WebFlux/R2DBC).

## Por qué no microservicios

- El dominio es cohesivo y de tamaño acotado; separarlo en servicios añadiría
  complejidad operativa (despliegue, red, consistencia distribuida) sin
  beneficio claro en esta etapa.
- Un monolito modular permite evolucionar límites internos con bajo costo y, si
  en el futuro fuera necesario, extraer un módulo a un servicio independiente.

## Dependencias permitidas entre módulos

- `project`, `activity`, `evm` y `dashboard` **pueden** depender de `shared`.
- `dashboard` y `evm` **pueden** leer datos de `project` y `activity` a través de
  sus servicios o abstracciones expuestas, no accediendo directamente a sus
  repositorios internos.
- `shared` **no** depende de ningún módulo funcional.
- Se evitan dependencias circulares entre módulos.
