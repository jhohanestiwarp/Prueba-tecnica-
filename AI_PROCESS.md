# AI Process

## Información del ejercicio

- **Proyecto:** evm-management
- **Objetivo:** aplicación de gestión de proyectos con indicadores Earned Value
  Management (EVM).
- **Fase actual:** CRUD de proyectos implementado sobre la base técnica. Aún no se implementa
  el resto del dominio funcional (actividades, EVM, dashboard, frontend).
- **Stack:** Java 21, Spring Boot 4.1.0, PostgreSQL, Flyway, Gradle Wrapper.

## Herramientas de IA utilizadas

- GitHub Copilot (agente de codificación en VS Code).

## Registro cronológico de prompts

### Prompt 1

- **Número:** 1
- **Fecha:** 2026-08-02
- **Herramienta utilizada:** GitHub Copilot (agente en VS Code)
- **Objetivo:** preparar la base técnica del proyecto (configuración y
  estructura inicial) para una aplicación de gestión de proyectos con
  indicadores EVM, sin implementar todavía el dominio funcional.
- **Texto exacto del prompt:**

```
Actúa como ingeniero senior Java y prepara la base técnica de este proyecto para desarrollar una aplicación de gestión de proyectos con indicadores Earned Value Management (EVM).

IMPORTANTE

Esta es únicamente la fase de configuración y estructura inicial.

No implementes todavía:

- CRUD de proyectos.
- CRUD de actividades.
- EvmCalculator.
- Indicadores EVM.
- Dashboard.
- Frontend.
- Autenticación.
- Usuarios.
- Roles.
- Spring Security.
- Microservicios.

El objetivo de esta fase es dejar una base limpia, profesional, compilable y lista para comenzar el desarrollo funcional.

==================================================
1. INSPECCIÓN INICIAL
==================================================

Antes de modificar archivos:

1. Revisa:
   - build.gradle
   - settings.gradle
   - gradle.properties
   - estructura src/main y src/test
   - application.properties o application.yml
   - versión de Java
   - versión de Spring Boot
   - dependencias existentes

2. Identifica el sistema operativo y utiliza el Gradle Wrapper apropiado:
   - Windows: .\gradlew.bat
   - Linux/macOS: ./gradlew

3. Ejecuta inicialmente:

   clean test

y después:

   clean build

4. Registra cualquier error que ya exista antes de hacer modificaciones.

No uses una instalación global de Gradle. Usa únicamente el Gradle Wrapper incluido en el proyecto.

==================================================
2. VALIDAR EL NOMBRE DEL PROYECTO
==================================================

La aplicación debe representar un sistema de gestión EVM.

Configuración esperada:

- Nombre del proyecto: evm-management
- Paquete base recomendado: com.trycore.evm
- Java: 21
- Packaging: JAR
- Configuración: YAML

Si el paquete todavía es com.example.demo, renómbralo de forma segura a:

com.trycore.evm

También renombra la clase principal a:

EvmManagementApplication

Si ya existe un paquete profesional distinto, no lo cambies automáticamente. Repórtalo antes de decidir.

Después del cambio, actualiza correctamente:

- package declarations
- imports
- rutas de pruebas
- nombres de clases
- configuración relacionada

==================================================
3. DEPENDENCIAS
==================================================

Verifica que el proyecto tenga únicamente las dependencias necesarias para esta solución:

- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Validation
- Flyway Migration
- Lombok
- Spring Boot Actuator
- Spring Boot DevTools
- H2 Database para pruebas
- Spring Boot Test

No agregues:

- Spring Security
- OAuth2
- JWT
- WebFlux
- R2DBC
- MongoDB
- Redis
- RabbitMQ
- Kafka
- Thymeleaf
- Spring Data REST

No cambies versiones arbitrariamente.

Si una dependencia ya está gestionada por Spring Boot, no declares manualmente una versión innecesaria.

Todavía no agregues Swagger ni JaCoCo. Se configurarán en una fase posterior.

==================================================
4. ESTRUCTURA DE ARQUITECTURA
==================================================

La solución usará un monolito modular organizado por funcionalidad.

Documenta en docs/ARCHITECTURE.md la siguiente estructura objetivo:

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

No crees clases vacías, interfaces sin uso, archivos .gitkeep ni implementaciones de negocio únicamente para representar carpetas.

En esta fase solo crea las clases compartidas que realmente sean necesarias para que la base funcione.

==================================================
5. CONFIGURACIÓN DE APLICACIÓN
==================================================

Usa application.yml como configuración principal.

Configura PostgreSQL mediante variables de entorno, con valores locales por defecto.

La configuración debe contemplar:

- Puerto del backend: 8080
- Base de datos: evm_management
- Host PostgreSQL: localhost
- Puerto PostgreSQL: 5432
- Usuario configurable
- Contraseña configurable
- Hibernate ddl-auto: validate
- Flyway habilitado
- Actuator health habilitado
- Formato de fechas consistente
- Zona horaria UTC para persistencia

No guardes contraseñas reales ni secretos en el repositorio.

Crea también:

src/test/resources/application-test.yml

Para pruebas usa H2 en modo compatible con PostgreSQL cuando sea posible.

No permitas que la configuración de pruebas dependa de una base PostgreSQL externa.

==================================================
6. DOCKER
==================================================

Crea docker-compose.yml únicamente para PostgreSQL.

Debe incluir:

- Imagen oficial estable de PostgreSQL.
- Base de datos evm_management.
- Usuario y contraseña para desarrollo local.
- Puerto 5432.
- Volumen persistente.
- Healthcheck.
- Variables de entorno claramente identificadas.

No dockerices todavía el backend ni el frontend.

Crea un archivo .env.example con las variables necesarias, pero no crees ni subas un archivo .env con credenciales reales.

==================================================
7. FLYWAY
==================================================

Crea la ruta:

src/main/resources/db/migration

No crees todavía las tablas Project ni Activity.

Agrega únicamente un archivo README.md dentro de esa carpeta explicando que las migraciones SQL versionadas se incorporarán con cada módulo funcional.

No uses schema.sql ni data.sql junto con Flyway.

==================================================
8. MANEJO DE ERRORES
==================================================

Crea una base sencilla para errores REST:

- ApiErrorResponse
- GlobalExceptionHandler

ApiErrorResponse debe poder devolver:

- timestamp
- status
- error
- message
- path
- validationErrors, cuando aplique

GlobalExceptionHandler debe manejar como mínimo:

- MethodArgumentNotValidException
- ConstraintViolationException
- HttpMessageNotReadableException
- Exception general sin exponer stack traces al cliente

No crees todavía excepciones de Project o Activity.

No uses una envoltura genérica para todas las respuestas exitosas. Los endpoints exitosos deben poder devolver DTO directamente.

==================================================
9. DOCUMENTACIÓN
==================================================

Crea o actualiza README.md con:

- Nombre del proyecto.
- Objetivo general.
- Tecnologías utilizadas.
- Requisitos locales.
- Cómo ejecutar PostgreSQL.
- Cómo ejecutar el backend.
- Cómo ejecutar las pruebas.
- Estructura prevista.
- Variables de entorno.
- Estado actual del desarrollo.

Aclara que todavía no se ha implementado el dominio funcional.

Crea docs/ARCHITECTURE.md explicando:

- Monolito modular.
- Organización por funcionalidad.
- Responsabilidad de controller, service, repository, mapper, entity y DTO.
- Motivo para utilizar Spring MVC y JPA en lugar de WebFlux y R2DBC.
- Motivo para no implementar microservicios.
- Dependencias permitidas entre módulos.

==================================================
10. AI_PROCESS.md
==================================================

Crea AI_PROCESS.md en la raíz.

Debe incluir inicialmente:

# AI Process

## Información del ejercicio

## Herramientas de IA utilizadas

## Registro cronológico de prompts

## Cómo aprendí Earned Value Management

## Validación de fórmulas

## Decisiones en las que no seguí a la IA

## Decisión de arquitectura independiente

## Reflexión final

Dentro de "Registro cronológico de prompts", registra este prompt exactamente como fue recibido, sin resumirlo ni parafrasearlo.

Incluye:

- Número del prompt.
- Fecha.
- Herramienta utilizada.
- Objetivo.
- Texto exacto del prompt.
- Resultado de la interacción.
- Decisiones tomadas después de revisar la respuesta.

No inventes todavía decisiones que no hayan ocurrido. Usa marcadores pendientes cuando corresponda.

==================================================
11. GITFLOW
==================================================

Antes de ejecutar comandos Git, revisa si la carpeta ya pertenece a un repositorio.

Si NO está inicializado:

1. Inicializa Git.
2. Utiliza main como rama principal.
3. Crea un commit inicial con el proyecto generado:

   Initialize Spring Boot EVM project

4. Crea la rama develop desde main.
5. Crea desde develop:

   feature/backend-foundation

Si Git ya está inicializado:

- No sobrescribas el historial.
- No elimines ramas.
- No ejecutes force push.
- No cambies el remoto.
- Verifica la rama actual.
- Realiza los cambios en feature/backend-foundation.
- Si esa rama ya existe, úsala.

Si detectas que el repositorio contiene código del proyecto bancario anterior o archivos ajenos a este nuevo proyecto, no mezcles ambos desarrollos. Detente y repórtalo.

Cuando la fase termine correctamente, crea un commit descriptivo:

Configure backend project foundation

No hagas merge hacia develop ni main.

No hagas push si no existe un remoto configurado o si no hay autenticación disponible. En ese caso, reporta los comandos que deberán ejecutarse manualmente.

==================================================
12. VALIDACIÓN FINAL
==================================================

Al finalizar:

1. Ejecuta todas las pruebas.
2. Ejecuta el build completo.
3. Verifica que la aplicación pueda iniciar.
4. Verifica el endpoint:

   GET /actuator/health

5. No deshabilites pruebas para lograr un build exitoso.
6. No ocultes errores.
7. No uses versiones SNAPSHOT adicionales.
8. No dejes TODO, FIXME, código comentado ni imports sin uso.
9. No implementes funcionalidades fuera del alcance de esta fase.

Genera FOUNDATION_REPORT.md con:

- Estado inicial del proyecto.
- Dependencias encontradas.
- Dependencias agregadas o eliminadas.
- Archivos creados.
- Archivos modificados.
- Configuración realizada.
- Comandos ejecutados.
- Resultado de las pruebas.
- Resultado del build.
- Resultado del arranque.
- Estado de Git y rama actual.
- Riesgos o pendientes encontrados.
- Próximo paso recomendado.

Al final de tu respuesta muestra:

1. Resumen de lo realizado.
2. Árbol final de archivos relevantes.
3. Resultado exacto de las pruebas.
4. Resultado exacto del build.
5. Rama actual.
6. Commit creado.
7. Errores o pendientes.
8. Confirmación de que no se implementó todavía Project, Activity, EVM, Dashboard ni Frontend.

No continúes automáticamente con otra fase.
```

- **Resultado de la interacción:** se preparó la base técnica del backend:
  limpieza de dependencias en `build.gradle`, migración de configuración a
  `application.yml`, perfil de pruebas con H2 (`application-test.yml`), manejo
  global de errores (`ApiErrorResponse`, `GlobalExceptionHandler`),
  `docker-compose.yml` para PostgreSQL, `.env.example`, carpeta de migraciones
  Flyway con README, documentación (`README.md`, `docs/ARCHITECTURE.md`) e
  inicialización de Git con el flujo de ramas solicitado.
- **Decisiones tomadas después de revisar la respuesta:**
  - El paquete base ya era `com.trycore.evm` y la clase principal ya se llamaba
    `EvmManagementApplication`; **no** fue necesario renombrar nada.
  - Se conservaron los *starters* modulares de Spring Boot 4.x
    (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway` y los `*-test`),
    ya que en Spring Boot 4 son los nombres correctos y los *starters* de test
    incluyen `spring-boot-starter-test` de forma transitiva.
  - Se eliminó `spring-boot-h2console` (no requerido) y se movió H2 a
    `testRuntimeOnly` para restringirlo a pruebas.

### Prompt 2

- **Número:** 2
- **Fecha:** 2026-08-02
- **Herramienta utilizada:** GitHub Copilot (agente en VS Code)
- **Objetivo:** implementar exclusivamente el CRUD de proyectos (entidad, DTOs,
  mapper, repositorio, servicio, controlador, excepción, migración Flyway `V1`,
  pruebas unitarias y de integración) sobre la base técnica existente, sin
  avanzar a otras fases.
- **Texto exacto del prompt:**

```
"Actúa como ingeniero senior Java y continúa el desarrollo de la aplicación EVM desde la base técnica existente.

Esta fase implementará exclusivamente el CRUD de proyectos.

Tecnologías actuales:

- Java 21
- Spring Boot 4.1.0
- Gradle
- Spring MVC
- Spring Data JPA
- PostgreSQL
- H2 para pruebas
- Flyway
- Bean Validation
- JUnit 5
- Mockito
- MockMvc

IMPORTANTE:

No implementes todavía:

- Actividades.
- CRUD de actividades.
- EvmCalculator.
- Indicadores EVM.
- Dashboard.
- Frontend.
- Autenticación.
- Usuarios.
- Roles.
- Spring Security.
- Swagger/OpenAPI.
- JaCoCo.
- Microservicios.

No continúes automáticamente con otra fase cuando termines.

==================================================
1. VALIDACIÓN INICIAL
==================================================

Antes de modificar archivos, ejecuta:

git status
git branch --show-current
git log --oneline --decorate --graph --all -15

Verifica que:

- La rama actual sea feature/project-crud.
- El working tree esté limpio.
- La rama develop exista.
- La base técnica esté integrada.
- No existan archivos pendientes.

No trabajes directamente sobre main o develop.

Después ejecuta:

.\gradlew.bat clean test
.\gradlew.bat clean build

Registra el estado inicial y cualquier error existente.

Usa siempre el Gradle Wrapper. No uses una instalación global de Gradle.

==================================================
2. INSPECCIÓN DEL PROYECTO
==================================================

Revisa antes de implementar:

- build.gradle
- settings.gradle
- src/main/resources/application.yml
- src/test/resources/application-test.yml
- docker-compose.yml
- GlobalExceptionHandler
- ApiErrorResponse
- README.md
- docs/ARCHITECTURE.md
- AI_PROCESS.md
- FOUNDATION_REPORT.md
- configuración actual de Flyway

Respeta la arquitectura existente organizada por funcionalidad.

No cambies versiones ni agregues dependencias salvo que exista una necesidad técnica real y directamente relacionada con esta fase.

==================================================
3. ENTIDAD PROJECT
==================================================

Crea:

src/main/java/com/trycore/evm/project/entity/Project.java

La entidad debe tener únicamente estos campos:

- id: Long
- name: String
- description: String
- cutOffDate: LocalDate
- createdAt: Instant
- updatedAt: Instant

Configuración:

- Tabla: projects
- id generado mediante estrategia IDENTITY.
- Usa anotaciones de jakarta.persistence.
- No uses borrado lógico.
- No implementes todavía relaciones con Activity.

Restricciones:

name:
- obligatorio
- máximo 120 caracteres
- almacenar el valor sin espacios innecesarios al inicio o al final

description:
- opcional
- máximo 1000 caracteres

cutOffDate:
- obligatoria
- puede ser una fecha pasada, presente o futura

createdAt:
- generado automáticamente al crear
- no actualizable
- almacenado en UTC
- no recibido desde el cliente

updatedAt:
- generado automáticamente al crear
- actualizado automáticamente cuando se modifica la entidad
- almacenado en UTC
- no recibido desde el cliente

Puedes utilizar @PrePersist y @PreUpdate para manejar createdAt y updatedAt.

No agregues campos como:

- code
- status
- ownerId
- budget
- startDate
- endDate
- active

==================================================
4. MIGRACIÓN FLYWAY
==================================================

Crea:

src/main/resources/db/migration/V1__create_projects_table.sql

Debe crear la tabla projects con:

- id BIGINT generado por identidad y llave primaria
- name VARCHAR(120) NOT NULL
- description VARCHAR(1000)
- cut_off_date DATE NOT NULL
- created_at TIMESTAMP WITH TIME ZONE NOT NULL
- updated_at TIMESTAMP WITH TIME ZONE NOT NULL

La migración debe ser compatible con:

- PostgreSQL
- H2 en modo PostgreSQL

Usa una definición de identidad compatible, por ejemplo:

BIGINT GENERATED BY DEFAULT AS IDENTITY

No uses:

- schema.sql
- data.sql
- ddl-auto=create
- ddl-auto=update

Mantén:

spring.jpa.hibernate.ddl-auto: validate

No insertes datos de prueba en V1.

Flyway debe ejecutar la migración tanto en el perfil normal como en el perfil test.

==================================================
5. DTO DE ENTRADA Y SALIDA
==================================================

Crea:

src/main/java/com/trycore/evm/project/dto/ProjectCreateRequest.java
src/main/java/com/trycore/evm/project/dto/ProjectUpdateRequest.java
src/main/java/com/trycore/evm/project/dto/ProjectResponse.java

Utiliza Java records cuando sea apropiado.

ProjectCreateRequest:

- name
- description
- cutOffDate

ProjectUpdateRequest:

- name
- description
- cutOffDate

ProjectResponse:

- id
- name
- description
- cutOffDate
- createdAt
- updatedAt

Validaciones para los DTO de entrada:

name:
- @NotBlank
- @Size(max = 120)

description:
- @Size(max = 1000)

cutOffDate:
- @NotNull

Usa mensajes claros, por ejemplo:

- Project name is required
- Project name must not exceed 120 characters
- Project description must not exceed 1000 characters
- Cut-off date is required

No expongas la entidad JPA directamente desde ningún endpoint.

==================================================
6. MAPPER
==================================================

Crea:

src/main/java/com/trycore/evm/project/mapper/ProjectMapper.java

Debe implementar:

- Project toEntity(ProjectCreateRequest request)
- void updateEntity(ProjectUpdateRequest request, Project project)
- ProjectResponse toResponse(Project project)

Reglas:

- Debe ser un componente de Spring o una clase estática sencilla, según el estilo actual del proyecto.
- No agregues MapStruct.
- No debe consultar repositorios.
- No debe contener lógica HTTP.
- No debe lanzar excepciones de negocio.
- No debe asignar id.
- No debe modificar createdAt.
- No debe generar createdAt ni updatedAt si la entidad los administra.
- Debe aplicar trim al nombre antes de guardarlo.
- Si description no es null, puede normalizar espacios iniciales y finales sin alterar su contenido interno.

==================================================
7. REPOSITORIO
==================================================

Crea:

src/main/java/com/trycore/evm/project/repository/ProjectRepository.java

Debe extender:

JpaRepository<Project, Long>

No agregues consultas que no sean necesarias.

No agregues:

- paginación
- búsqueda por nombre
- nombres únicos
- filtros
- Specifications
- consultas nativas

==================================================
8. EXCEPCIÓN PROJECT_NOT_FOUND
==================================================

Crea:

src/main/java/com/trycore/evm/project/exception/ProjectNotFoundException.java

Debe recibir el id y generar un mensaje como:

Project with id 25 was not found

Actualiza GlobalExceptionHandler para manejar esta excepción y devolver:

- HTTP 404
- error: PROJECT_NOT_FOUND
- message: mensaje de la excepción
- path
- timestamp
- validationErrors vacío o null, según el contrato actual

No expongas stack traces, nombres internos de clases ni detalles de la base de datos.

Mantén el manejo existente de:

- MethodArgumentNotValidException
- ConstraintViolationException
- HttpMessageNotReadableException
- Exception general

==================================================
9. SERVICIO
==================================================

Crea:

src/main/java/com/trycore/evm/project/service/ProjectService.java

Usa una clase concreta. No crees una interfaz y una implementación adicional si solo existiría una implementación.

Métodos obligatorios:

ProjectResponse create(ProjectCreateRequest request)

List<ProjectResponse> findAll()

ProjectResponse findById(Long id)

ProjectResponse update(Long id, ProjectUpdateRequest request)

void delete(Long id)

Reglas:

- Usa @Transactional en create, update y delete.
- Usa @Transactional(readOnly = true) en findAll y findById.
- La lógica debe permanecer fuera del controlador.
- findAll debe devolver una lista vacía si no hay registros.
- findById debe lanzar ProjectNotFoundException cuando no exista.
- update debe modificar la entidad existente.
- update no debe borrar y volver a crear el proyecto.
- update debe conservar id y createdAt.
- delete debe validar primero que el proyecto exista.
- No uses getReferenceById cuando sea necesario comprobar existencia.
- No captures Exception de forma genérica.
- No implementes nombres únicos.
- No implementes cálculos EVM.
- No implementes Activity.

==================================================
10. CONTROLADOR REST
==================================================

Crea:

src/main/java/com/trycore/evm/project/controller/ProjectController.java

Ruta base:

/api/projects

Endpoints:

--------------------------------------------------
POST /api/projects
--------------------------------------------------

- Recibe ProjectCreateRequest.
- Usa @Valid.
- Crea un proyecto.
- Retorna HTTP 201 Created.
- Retorna ProjectResponse.
- Incluye el header:

Location: /api/projects/{id}

--------------------------------------------------
GET /api/projects
--------------------------------------------------

- Retorna HTTP 200.
- Retorna List<ProjectResponse>.
- Puede retornar una lista vacía.

--------------------------------------------------
GET /api/projects/{id}
--------------------------------------------------

- Retorna HTTP 200 cuando existe.
- Retorna ProjectResponse.
- Retorna HTTP 404 mediante ProjectNotFoundException cuando no existe.

--------------------------------------------------
PUT /api/projects/{id}
--------------------------------------------------

- Recibe ProjectUpdateRequest.
- Usa @Valid.
- Realiza una actualización completa.
- Retorna HTTP 200.
- Retorna ProjectResponse.
- Retorna HTTP 404 cuando no existe.

--------------------------------------------------
DELETE /api/projects/{id}
--------------------------------------------------

- Retorna HTTP 204 No Content.
- No retorna body.
- Retorna HTTP 404 cuando no existe.

Reglas del controlador:

- No debe contener lógica de negocio.
- No debe acceder directamente al repositorio.
- No debe devolver entidades JPA.
- No debe capturar excepciones.
- No debe usar una envoltura genérica para respuestas exitosas.
- Usa ResponseEntity únicamente cuando sea necesario para Location o un estado explícito.
- Mantén exactamente los códigos HTTP definidos.

==================================================
11. PRUEBAS UNITARIAS
==================================================

Crea pruebas unitarias para ProjectService con:

- JUnit 5
- Mockito
- MockitoExtension

No levantes el contexto de Spring en estas pruebas.

Cubre como mínimo:

1. Crear un proyecto correctamente.
2. Verificar que create guarda la entidad.
3. Consultar todos los proyectos.
4. Consultar cuando la lista está vacía.
5. Consultar un proyecto existente.
6. Consultar un proyecto inexistente.
7. Actualizar un proyecto existente.
8. Actualizar un proyecto inexistente.
9. Verificar que update conserva el id.
10. Verificar que update conserva createdAt.
11. Eliminar un proyecto existente.
12. Eliminar un proyecto inexistente.
13. Verificar las interacciones con ProjectRepository.
14. Verificar que no se invoca save cuando una actualización falla por proyecto inexistente.
15. Verificar que no se invoca delete cuando el proyecto no existe.

No hagas pruebas que solo validen que el resultado no sea null.

Verifica:

- valores
- excepciones
- interacciones
- cantidad de invocaciones
- conservación de campos

==================================================
12. PRUEBAS DE INTEGRACIÓN
==================================================

Crea pruebas de integración del controlador utilizando:

- Spring Boot Test
- MockMvc
- perfil test
- H2
- Flyway

Debe existir al menos una prueba para cada endpoint:

1. POST /api/projects retorna 201.
2. POST retorna header Location.
3. GET /api/projects retorna 200.
4. GET /api/projects/{id} retorna 200.
5. PUT /api/projects/{id} retorna 200.
6. DELETE /api/projects/{id} retorna 204.

Casos adicionales obligatorios:

7. GET de id inexistente retorna 404.
8. PUT de id inexistente retorna 404.
9. DELETE de id inexistente retorna 404.
10. POST con nombre vacío retorna 400.
11. POST con nombre compuesto solo por espacios retorna 400.
12. POST sin cutOffDate retorna 400.
13. POST con nombre mayor de 120 caracteres retorna 400.
14. POST con descripción mayor de 1000 caracteres retorna 400.
15. PUT con datos inválidos retorna 400.
16. Verificar el contrato de ApiErrorResponse para errores 400.
17. Verificar el contrato de ApiErrorResponse para PROJECT_NOT_FOUND.
18. Verificar que DELETE elimina realmente el registro.
19. Verificar que PUT mantiene el id.
20. Verificar que PUT mantiene createdAt.
21. Verificar que PUT actualiza updatedAt.
22. Verificar que GET de todos devuelve lista vacía cuando no existen proyectos.
23. Verificar que la entidad JPA no se expone directamente.

Las pruebas deben ser independientes.

Usa una estrategia confiable de limpieza:

- repository.deleteAll() en @BeforeEach
- @Transactional
- o una estrategia equivalente

No dependas del orden de ejecución.

No uses PostgreSQL externo para las pruebas.

Flyway debe aplicar V1 durante las pruebas y Hibernate debe validar el esquema.

==================================================
13. VALIDACIÓN MANUAL OPCIONAL
==================================================

Si Docker está disponible:

1. Ejecuta:

docker compose up -d

2. Verifica el estado:

docker compose ps

3. Ejecuta:

.\gradlew.bat bootRun

4. Prueba al menos:

GET /actuator/health

POST /api/projects

GET /api/projects

Si Docker no está disponible, no bloquees la fase. Registra el pendiente y valida completamente con H2.

No inventes resultados de PostgreSQL si no se ejecutaron realmente.

==================================================
14. CALIDAD DEL CÓDIGO
==================================================

Verifica:

- Sin TODO.
- Sin FIXME.
- Sin bloques comentados.
- Sin imports sin uso.
- Sin clases vacías.
- Sin variables sin uso.
- Sin lógica de negocio en el controlador.
- Sin acceso al repositorio desde el controlador.
- Sin exposición de entidades.
- Sin duplicación innecesaria.
- Sin strings mágicos repetidos cuando sea razonable centralizarlos.
- Nombres descriptivos.
- Métodos pequeños y con una responsabilidad clara.

No agregues abstracciones innecesarias.

No agregues una interfaz por cada clase únicamente para aparentar arquitectura.

==================================================
15. VALIDACIÓN FINAL
==================================================

Ejecuta:

.\gradlew.bat clean test

Después ejecuta:

.\gradlew.bat clean build

Confirma:

- Todas las pruebas pasan.
- Flyway aplica V1.
- Hibernate valida el esquema.
- El proyecto compila.
- El JAR se genera.
- No se deshabilitó ninguna prueba.
- No se cambió ddl-auto a create o update.
- No se implementaron componentes fuera del alcance.

Registra el resultado exacto:

- Duración.
- Cantidad total de pruebas.
- Cantidad de pruebas exitosas.
- Cantidad de pruebas fallidas.
- Resultado del build.

==================================================
16. DOCUMENTACIÓN
==================================================

Actualiza README.md con:

- Estado actual del CRUD de proyectos.
- Modelo Project.
- Endpoints disponibles.
- Ejemplos breves de request y response.
- Códigos HTTP.
- Cómo ejecutar las pruebas.
- Migración V1.
- Cómo ejecutar el backend.
- Qué funcionalidades continúan pendientes.

Actualiza:

docs/ARCHITECTURE.md

Incluye:

- Estructura real del módulo project.
- Flujo Controller → Service → Repository.
- Uso de DTO.
- Responsabilidad del mapper.
- Persistencia con JPA.
- Administración de createdAt y updatedAt.
- Manejo de ProjectNotFoundException.
- Dependencias entre paquetes.

No documentes Activity, EVM o Dashboard como implementados.

==================================================
17. AI_PROCESS.md
==================================================

Agrega este prompt completo y textual dentro de:

## Registro cronológico de prompts

Debe registrarse como el siguiente prompt después de la fase de fundación.

Incluye:

- Número del prompt.
- Fecha.
- Herramienta utilizada.
- Objetivo.
- Texto exacto del prompt.
- Resultado de la interacción.
- Decisiones tomadas después de revisar el resultado.

No resumas ni parafrasees el texto del prompt.

No inventes todavía decisiones en las que no se siguió a la IA.

Mantén como pendientes las secciones que aún no tengan información real.

==================================================
18. REPORTE DE LA FASE
==================================================

Crea:

PROJECT_CRUD_REPORT.md

Debe contener:

- Estado inicial.
- Rama utilizada.
- Commit base.
- Archivos creados.
- Archivos modificados.
- Entidad implementada.
- DTO implementados.
- Mapper implementado.
- Repositorio implementado.
- Servicio implementado.
- Controlador implementado.
- Excepción implementada.
- Modificaciones al GlobalExceptionHandler.
- Migración V1.
- Endpoints disponibles.
- Validaciones.
- Pruebas unitarias.
- Pruebas de integración.
- Resultado exacto de clean test.
- Resultado exacto de clean build.
- Cantidad total de pruebas.
- Problemas encontrados.
- Soluciones aplicadas.
- Decisiones técnicas.
- Validación con PostgreSQL, indicando honestamente si pudo realizarse.
- Funcionalidades no implementadas.
- Próximo paso recomendado.

==================================================
19. GIT Y COMMIT
==================================================

Al terminar:

1. Ejecuta:

git status
git diff
git diff --staged

2. Revisa que no existan archivos ajenos a esta fase.

3. Agrega los archivos necesarios.

4. Crea el commit:

Add project management CRUD

5. Ejecuta nuevamente:

git status
git log --oneline --decorate -10

6. Confirma que el working tree esté limpio.

7. Haz push únicamente de:

feature/project-crud

Comando esperado:

git push origin feature/project-crud

No hagas:

- merge hacia develop
- merge hacia main
- rebase de main
- force push
- eliminación de ramas
- creación o integración automática de Pull Request

==================================================
20. RESPUESTA FINAL
==================================================

Al finalizar muestra:

1. Resumen de lo implementado.
2. Árbol de archivos del módulo project.
3. Contrato de cada endpoint.
4. Contenido funcional de la migración V1.
5. Validaciones implementadas.
6. Pruebas unitarias implementadas.
7. Pruebas de integración implementadas.
8. Resultado exacto de clean test.
9. Resultado exacto de clean build.
10. Cantidad total de pruebas.
11. Rama actual.
12. Commit creado.
13. Estado del push.
14. Archivos de documentación actualizados.
15. Errores o pendientes.
16. Confirmación explícita de que no se implementaron todavía:

- Activity.
- CRUD de actividades.
- EvmCalculator.
- Indicadores EVM.
- Dashboard.
- Frontend.
- Autenticación.
- Swagger/OpenAPI.
- JaCoCo.

No continúes automáticamente con otra fase."
```

- **Resultado de la interacción:** se implementó el módulo `project` completo:
  entidad `Project` con `@PrePersist`/`@PreUpdate`, migración `V1`
  (`create_projects_table.sql`), DTOs (`ProjectCreateRequest`,
  `ProjectUpdateRequest`, `ProjectResponse`) con Bean Validation, `ProjectMapper`
  (componente de Spring con `trim`), `ProjectRepository` (`JpaRepository`),
  `ProjectNotFoundException`, `ProjectService` (transaccional) y
  `ProjectController` (`/api/projects`). Se actualizó `GlobalExceptionHandler`
  para traducir `ProjectNotFoundException` a `404 PROJECT_NOT_FOUND`. Se
  agregaron 9 pruebas unitarias (`ProjectServiceTest` con Mockito) y 18 de
  integración (`ProjectControllerIntegrationTest` con MockMvc + H2 + Flyway).
  `clean test` y `clean build` finalizaron con `BUILD SUCCESSFUL`; 29 pruebas en
  total, todas exitosas.
- **Decisiones tomadas después de revisar el resultado:**
  - En las pruebas unitarias se combinó un `ProjectRepository` simulado con un
    `ProjectMapper` real, para verificar valores y el `trim` de forma
    significativa además de las interacciones.
  - En las pruebas de integración el JSON se construye manualmente en lugar de
    inyectar `ObjectMapper`, porque Spring Boot 4 adopta Jackson 3 (paquete
    `tools.jackson`) y así se evita acoplar las pruebas a una versión concreta.
  - `@AutoConfigureMockMvc` se importó desde
    `org.springframework.boot.webmvc.test.autoconfigure` (nuevo paquete en
    Spring Boot 4) y se anotó explícitamente, dado que `@SpringBootTest` ya no
    configura `MockMvc` de forma automática.
  - La verificación de `updatedAt` en integración relee `createdAt`/`updatedAt`
    desde la base de datos (misma precisión) para evitar falsos negativos por
    truncamiento frente a valores en memoria.
  - Se aceptó que `GlobalExceptionHandler` (en `shared`) dependa de
    `project.exception`, porque el prompt exige que el manejador global traduzca
    `ProjectNotFoundException`.

### Revisión técnica posterior al Prompt 2

- **Número:** 2.1 (revisión técnica)
- **Fecha:** 2026-08-02
- **Herramienta utilizada:** GitHub Copilot (agente en VS Code)
- **Objetivo:** garantizar que la respuesta HTTP del `PUT` de proyectos incluya
  el `updatedAt` recién generado por `@PreUpdate`, mediante `saveAndFlush`, y
  ampliar la prueba de integración correspondiente, antes de crear el Pull
  Request.
- **Texto exacto del prompt:**

```
Antes de crear el Pull Request del CRUD de proyectos, realiza una corrección puntual en la rama feature/project-crud.

Problema detectado:

Project utiliza @PreUpdate para asignar updatedAt. En ProjectService.update se llama projectRepository.save(project) y acto seguido se convierte la entidad a ProjectResponse. Como @PreUpdate puede ejecutarse durante el flush de Hibernate, existe el riesgo de que la respuesta HTTP del PUT contenga el updatedAt anterior, aunque la base de datos sí quede actualizada.

Realiza únicamente estos ajustes:

1. Modifica ProjectService.update para garantizar que Hibernate ejecute @PreUpdate antes de construir ProjectResponse.
2. Usa una solución sencilla y compatible con JpaRepository, preferiblemente saveAndFlush, sin agregar EntityManager ni dependencias nuevas.
3. No modifiques createdAt manualmente.
4. No generes updatedAt en el mapper.
5. Conserva @PrePersist y @PreUpdate en Project.
6. Amplía la prueba de integración updatePreservesIdAndCreatedAtAndChangesUpdatedAt para comprobar también el cuerpo JSON retornado por PUT:
   - id se mantiene.
   - createdAt retornado es igual al anterior.
   - updatedAt retornado es posterior al anterior.
7. No elimines la verificación posterior contra la base de datos.
8. Ejecuta:
   .\gradlew.bat clean test
   .\gradlew.bat clean build
9. Actualiza PROJECT_CRUD_REPORT.md indicando la corrección.
10. Registra este prompt textualmente en AI_PROCESS.md como una revisión técnica posterior al Prompt 2.
11. Crea un nuevo commit separado con el mensaje:
   Ensure updated timestamp is returned after project update
12. Haz push únicamente a feature/project-crud.
13. No hagas merge ni crees Pull Request.
14. No implementes Activity, EVM, Dashboard, Frontend, Swagger ni JaCoCo.

Al final informa:
- Archivos modificados.
- Solución aplicada.
- Prueba agregada o modificada.
- Número total de pruebas.
- Resultado de clean test.
- Resultado de clean build.
- Commit creado.
- Estado del push.
```

- **Resultado de la interacción:** en `ProjectService.update` se reemplazó
  `save` por `saveAndFlush`, forzando el flush (y por tanto `@PreUpdate`) antes
  de construir `ProjectResponse`. Se amplió la prueba de integración
  `updatePreservesIdAndCreatedAtAndChangesUpdatedAt` para verificar el cuerpo
  JSON retornado por el `PUT` (`id` conservado, `createdAt` igual al anterior,
  `updatedAt` posterior al anterior), manteniendo la verificación posterior
  contra la base de datos. Se ajustó la prueba unitaria
  `updateModifiesExistingProjectPreservingIdAndCreatedAt` para simular y
  verificar `saveAndFlush`. `clean test` y `clean build` finalizaron con
  `BUILD SUCCESSFUL`; el total se mantiene en 29 pruebas, todas exitosas.
- **Decisiones tomadas después de revisar el resultado:**
  - No se introdujo `EntityManager` ni dependencias nuevas; `saveAndFlush` de
    `JpaRepository` es suficiente.
  - No se modificó `createdAt` manualmente ni se generó `updatedAt` en el
    mapper; se conservaron `@PrePersist` y `@PreUpdate` en `Project`.

## Cómo aprendí Earned Value Management

_Pendiente._ Se documentará al iniciar la implementación del dominio EVM.

## Validación de fórmulas

_Pendiente._ Se validarán las fórmulas EVM (PV, EV, AC, CV, SV, CPI, SPI, EAC,
ETC, VAC) cuando se implemente el `EvmCalculator`.

## Decisiones en las que no seguí a la IA

_Pendiente._ Aún no se han presentado decisiones de este tipo en esta fase.

## Decisión de arquitectura independiente

Se adoptó un **monolito modular organizado por funcionalidad** con stack
imperativo (Spring MVC + JPA). El detalle y la justificación se encuentran en
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Reflexión final

_Pendiente._ Se completará al cierre de fases posteriores.
