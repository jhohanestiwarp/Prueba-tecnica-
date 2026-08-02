# Foundation Report

Fase: configuración y estructura inicial del backend (base técnica).
Fecha: 2026-08-02
Sistema operativo: Windows (se usó `.\gradlew.bat`, únicamente el Gradle Wrapper).

## Estado inicial del proyecto

- Proyecto Spring Boot generado con:
  - Java 21, packaging JAR.
  - Spring Boot 4.1.0, Gradle Wrapper 9.5.1.
  - Paquete base **ya** `com.trycore.evm` y clase principal **ya**
    `EvmManagementApplication` → no fue necesario renombrar.
  - `settings.gradle` con `rootProject.name = 'evm-management'`.
  - Configuración en `application.properties` (solo `spring.application.name`).
  - Sin repositorio Git inicializado.
- Baseline ejecutado antes de modificar:
  - `.\gradlew.bat clean test` → **BUILD SUCCESSFUL** (sin errores previos).

## Dependencias encontradas

- `spring-boot-h2console`
- `spring-boot-starter-actuator`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-flyway`
- `spring-boot-starter-validation`
- `spring-boot-starter-webmvc`
- `flyway-database-postgresql`
- `lombok` (compileOnly + annotationProcessor)
- `spring-boot-devtools` (developmentOnly)
- `com.h2database:h2` (runtimeOnly)
- `org.postgresql:postgresql` (runtimeOnly)
- Test: `spring-boot-starter-actuator-test`, `-data-jpa-test`, `-flyway-test`,
  `-validation-test`, `-webmvc-test`, `junit-platform-launcher`, lombok de test.

## Dependencias agregadas o eliminadas

- **Eliminada:** `spring-boot-h2console` (no requerida por la solución).
- **Cambio de alcance:** `com.h2database:h2` movido de `runtimeOnly` a
  `testRuntimeOnly` (H2 solo para pruebas).
- **No se agregó** `spring-boot-starter-test` de forma explícita: en Spring
  Boot 4.x cada *starter* de test (`*-test`) lo incorpora de forma transitiva,
  por lo que declararlo sería redundante.
- Se conservaron los nombres modulares de Spring Boot 4.x
  (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway`, `*-test`), que son
  los correctos para esta versión.
- No se agregaron: Spring Security, OAuth2, JWT, WebFlux, R2DBC, MongoDB, Redis,
  RabbitMQ, Kafka, Thymeleaf, Spring Data REST, Swagger ni JaCoCo.
- No se modificaron versiones (gestionadas por el BOM de Spring Boot).

## Archivos creados

- `src/main/resources/application.yml`
- `src/test/resources/application-test.yml`
- `src/main/java/com/trycore/evm/shared/response/ApiErrorResponse.java`
- `src/main/java/com/trycore/evm/shared/exception/GlobalExceptionHandler.java`
- `src/main/resources/db/migration/README.md`
- `src/test/java/com/trycore/evm/ActuatorHealthTest.java`
- `docker-compose.yml`
- `.env.example`
- `README.md`
- `docs/ARCHITECTURE.md`
- `AI_PROCESS.md`
- `FOUNDATION_REPORT.md`

## Archivos modificados

- `build.gradle` (limpieza de dependencias y alcances).
- `.gitignore` (se ignora `.env`).
- `src/test/java/com/trycore/evm/EvmManagementApplicationTests.java`
  (`@ActiveProfiles("test")`).

## Archivos eliminados

- `src/main/resources/application.properties` (reemplazado por `application.yml`).

## Configuración realizada

- `application.yml`: puerto 8080; datasource PostgreSQL vía variables de entorno
  con valores locales por defecto (`evm_management`, `localhost:5432`); Hibernate
  `ddl-auto: validate`; zona horaria UTC para persistencia (`hibernate.jdbc.time_zone`);
  Flyway habilitado (`classpath:db/migration`); Jackson en UTC con formato de
  fecha ISO; Actuator exponiendo solo `health`.
- `application-test.yml`: H2 en memoria en modo compatible PostgreSQL; sin
  dependencia de una base externa.
- Manejo de errores REST: `ApiErrorResponse` (timestamp, status, error, message,
  path, validationErrors) y `GlobalExceptionHandler`
  (`MethodArgumentNotValidException`, `ConstraintViolationException`,
  `HttpMessageNotReadableException` y `Exception` genérica sin exponer stack
  traces). No se usa envoltura genérica para respuestas exitosas.
- Docker Compose solo para PostgreSQL 17 (volumen persistente + healthcheck).
- Flyway: carpeta `db/migration` con README (sin tablas todavía; sin
  `schema.sql`/`data.sql`).

## Comandos ejecutados

- `.\gradlew.bat clean test` (baseline) → BUILD SUCCESSFUL.
- `.\gradlew.bat clean build` → BUILD SUCCESSFUL.
- `.\gradlew.bat test` (con smoke test de health) → BUILD SUCCESSFUL.
- `.\gradlew.bat clean build` (final) → BUILD SUCCESSFUL.
- `git init` + flujo de ramas (`main`, `develop`, `feature/backend-foundation`).

## Resultado de las pruebas

- 2 pruebas ejecutadas, 0 fallos:
  - `EvmManagementApplicationTests.contextLoads` (perfil `test`, H2).
  - `ActuatorHealthTest.healthEndpointReturnsUp` (servidor en puerto aleatorio;
    `GET /actuator/health` → 200 con `"status":"UP"`).

## Resultado del build

- `.\gradlew.bat clean build` → **BUILD SUCCESSFUL** (9 tareas ejecutadas;
  `bootJar` generado).

## Resultado del arranque

- Verificado mediante `ActuatorHealthTest`: el contexto web completo arranca y
  `GET /actuator/health` responde `200` con `{"status":"UP"}` usando el perfil
  de pruebas (H2).
- El arranque contra PostgreSQL requiere la base levantada
  (`docker compose up -d`). Docker no se ejecutó en este entorno porque el daemon
  no estaba activo; el arranque real se validó vía el smoke test con H2.

## Estado de Git y rama actual

- Repositorio inicializado (no existía previamente).
- Historial:
  - `efca9b7` (main, develop) — Initialize Spring Boot EVM project.
  - `de35501` (feature/backend-foundation) — Configure backend project foundation.
- Rama actual: `feature/backend-foundation`.
- Sin remoto configurado → no se hizo push. Para publicar manualmente:
  ```bash
  git remote add origin <URL_DEL_REMOTO>
  git push -u origin main
  git push -u origin develop
  git push -u origin feature/backend-foundation
  ```

## Riesgos o pendientes encontrados

- El arranque contra PostgreSQL no se validó en vivo por no haber daemon Docker
  activo; queda cubierto por el smoke test con H2.
- H2 en modo PostgreSQL no es 100% equivalente a PostgreSQL; las migraciones
  Flyway deberán probarse contra PostgreSQL real al crecer el esquema.
- `FOUNDATION_REPORT.md` se añade en un commit posterior al de la fundación.

## Próximo paso recomendado

- Implementar el módulo `project`: entidad `Project`, primera migración Flyway
  (`V1__create_project_table.sql`), repositorio, DTOs, mapper, service y
  controller con validación.

## Fuera de alcance (no implementado en esta fase)

No se implementaron: CRUD de `Project`, CRUD de `Activity`, `EvmCalculator`,
indicadores EVM, dashboard, frontend, autenticación, usuarios, roles, Spring
Security ni microservicios.
