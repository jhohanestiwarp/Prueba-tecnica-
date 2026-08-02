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

> En esta fase inicial solo se crean las clases compartidas estrictamente
> necesarias (`shared/exception`, `shared/response`). Las carpetas restantes
> representan la estructura objetivo y se irán poblando con cada módulo
> funcional. No se crean clases vacías ni marcadores de carpeta.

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
