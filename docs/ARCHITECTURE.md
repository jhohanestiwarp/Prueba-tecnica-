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
> `shared/response`), está completamente poblado el módulo `project`. Las
> carpetas `activity`, `evm` y `dashboard` siguen representando la estructura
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
