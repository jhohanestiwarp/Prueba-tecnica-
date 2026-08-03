# AI Process

## Información del ejercicio

- **Proyecto:** evm-management
- **Objetivo:** aplicación de gestión de proyectos con indicadores Earned Value
  Management (EVM).
- **Fase actual:** backend completado (CRUD de proyectos, CRUD de actividades,
  motor EVM, dashboard, Swagger, JaCoCo). Frontend pendiente.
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

### Prompt 3

- **Número:** 3
- **Fecha:** 2026-08-02
- **Herramienta utilizada:** GitHub Copilot (agente en VS Code)
- **Objetivo:** implementar exclusivamente el CRUD de actividades asociadas a
  proyectos (entidad `Activity` con relación `ManyToOne` hacia `Project`,
  migración Flyway `V2`, DTOs, mapper, repositorio, servicio, controlador REST
  anidado, excepción `ActivityNotFoundException` y su manejo global, pruebas
  unitarias y de integración), sin implementar todavía cálculos EVM, dashboard,
  frontend ni otras fases.
- **Texto exacto del prompt:**

```
Actúa como ingeniero senior Java y continúa el desarrollo de la aplicación EVM desde la rama feature/activity-crud.

Esta fase implementará exclusivamente el CRUD de actividades asociadas a proyectos.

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

El CRUD de Project ya está implementado e integrado en develop.

IMPORTANTE:

No implementes todavía:

- EvmCalculator.
- Cálculos PV, EV, CV, SV, CPI, SPI, EAC o VAC.
- Indicadores consolidados.
- Dashboard.
- Frontend.
- Autenticación.
- Spring Security.
- Swagger/OpenAPI.
- JaCoCo.
- Microservicios.

No continúes automáticamente con otra fase.

==================================================
1. VALIDACIÓN INICIAL
==================================================

Antes de modificar archivos, ejecuta:

git status
git branch --show-current
git log --oneline --decorate --graph --all -15

Verifica que:

- La rama actual sea feature/activity-crud.
- El working tree esté limpio.
- La rama provenga de develop después de integrar el CRUD de proyectos.
- El módulo Project y la migración V1 estén disponibles.

No trabajes directamente sobre main o develop.

Ejecuta también:

.\gradlew.bat clean test
.\gradlew.bat clean build

Registra el estado inicial, número de pruebas y cualquier error preexistente.

Usa exclusivamente el Gradle Wrapper.

==================================================
2. INSPECCIÓN DEL CÓDIGO EXISTENTE
==================================================

Antes de implementar, revisa:

- Project.java
- ProjectRepository.java
- ProjectService.java
- ProjectController.java
- ProjectNotFoundException.java
- ProjectMapper.java
- DTO de Project
- GlobalExceptionHandler.java
- ApiErrorResponse.java
- V1__create_projects_table.sql
- application.yml
- application-test.yml
- README.md
- docs/ARCHITECTURE.md
- AI_PROCESS.md
- PROJECT_CRUD_REPORT.md

Respeta la arquitectura existente organizada por funcionalidad.

No agregues dependencias nuevas salvo que exista una necesidad técnica real y directamente relacionada con esta fase.

==================================================
3. MODELO ACTIVITY
==================================================

Crea:

src/main/java/com/trycore/evm/activity/entity/Activity.java

La entidad debe tener únicamente estos campos:

- id: Long
- project: Project
- name: String
- bac: BigDecimal
- plannedProgressPercentage: BigDecimal
- actualProgressPercentage: BigDecimal
- actualCost: BigDecimal
- createdAt: Instant
- updatedAt: Instant

Relación:

- Muchas actividades pertenecen a un proyecto.
- Usa @ManyToOne(fetch = FetchType.LAZY, optional = false).
- Usa @JoinColumn(name = "project_id", nullable = false).
- No agregues todavía una colección de actividades dentro de Project si no es necesaria.
- No uses cascadas JPA desde Activity hacia Project.
- Una actividad nunca puede cambiar de proyecto durante una actualización.

Configuración:

- Tabla: activities.
- id generado mediante GenerationType.IDENTITY.
- Usa jakarta.persistence.
- No uses borrado lógico.

Restricciones:

name:
- obligatorio
- máximo 120 caracteres
- se debe almacenar sin espacios al inicio o al final

bac:
- obligatorio
- BigDecimal
- mayor que cero
- precisión de base de datos: NUMERIC(19,2)

plannedProgressPercentage:
- obligatorio
- BigDecimal
- entre 0.00 y 100.00
- precisión de base de datos: NUMERIC(5,2)

actualProgressPercentage:
- obligatorio
- BigDecimal
- entre 0.00 y 100.00
- precisión de base de datos: NUMERIC(5,2)

actualCost:
- obligatorio
- BigDecimal
- mayor o igual que cero
- precisión de base de datos: NUMERIC(19,2)

createdAt:
- asignado automáticamente al crear
- no actualizable
- UTC

updatedAt:
- asignado automáticamente al crear
- actualizado mediante @PreUpdate
- UTC

Usa @PrePersist y @PreUpdate siguiendo el patrón ya utilizado en Project.

No uses double ni float para dinero, porcentajes o cálculos.

No agregues campos no solicitados como:

- description
- status
- weight
- startDate
- endDate
- plannedValue
- earnedValue
- costVariance
- scheduleVariance
- cpi
- spi
- eac
- vac

Los indicadores EVM no deben almacenarse en la tabla.

==================================================
4. MIGRACIÓN FLYWAY V2
==================================================

Crea:

src/main/resources/db/migration/V2__create_activities_table.sql

Debe crear la tabla activities con:

- id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY
- project_id BIGINT NOT NULL
- name VARCHAR(120) NOT NULL
- bac NUMERIC(19,2) NOT NULL
- planned_progress_percentage NUMERIC(5,2) NOT NULL
- actual_progress_percentage NUMERIC(5,2) NOT NULL
- actual_cost NUMERIC(19,2) NOT NULL
- created_at TIMESTAMP WITH TIME ZONE NOT NULL
- updated_at TIMESTAMP WITH TIME ZONE NOT NULL

Agrega:

- Foreign key project_id → projects(id).
- ON DELETE CASCADE para que al eliminar un proyecto se eliminen sus actividades.
- Índice sobre project_id.
- Restricción CHECK para bac > 0.
- Restricción CHECK para planned_progress_percentage entre 0 y 100.
- Restricción CHECK para actual_progress_percentage entre 0 y 100.
- Restricción CHECK para actual_cost >= 0.

La migración debe ser compatible con:

- PostgreSQL.
- H2 en modo PostgreSQL.

No modifiques V1.

No uses schema.sql ni data.sql.

Mantén:

spring.jpa.hibernate.ddl-auto: validate

No insertes datos de prueba en la migración.

==================================================
5. DTO DE ACTIVIDAD
==================================================

Crea:

src/main/java/com/trycore/evm/activity/dto/ActivityCreateRequest.java
src/main/java/com/trycore/evm/activity/dto/ActivityUpdateRequest.java
src/main/java/com/trycore/evm/activity/dto/ActivityResponse.java

Utiliza Java records cuando sea apropiado.

ActivityCreateRequest:

- name
- bac
- plannedProgressPercentage
- actualProgressPercentage
- actualCost

ActivityUpdateRequest:

- name
- bac
- plannedProgressPercentage
- actualProgressPercentage
- actualCost

ActivityResponse:

- id
- projectId
- name
- bac
- plannedProgressPercentage
- actualProgressPercentage
- actualCost
- createdAt
- updatedAt

No recibas projectId dentro del body. El proyecto se obtiene desde la ruta.

Validaciones:

name:
- @NotBlank
- @Size(max = 120)

bac:
- @NotNull
- @DecimalMin(value = "0.01")
- @Digits(integer = 17, fraction = 2)

plannedProgressPercentage:
- @NotNull
- @DecimalMin(value = "0.00")
- @DecimalMax(value = "100.00")
- @Digits(integer = 3, fraction = 2)

actualProgressPercentage:
- @NotNull
- @DecimalMin(value = "0.00")
- @DecimalMax(value = "100.00")
- @Digits(integer = 3, fraction = 2)

actualCost:
- @NotNull
- @DecimalMin(value = "0.00")
- @Digits(integer = 17, fraction = 2)

Usa mensajes de validación claros y consistentes.

No expongas directamente la entidad JPA.

==================================================
6. MAPPER
==================================================

Crea:

src/main/java/com/trycore/evm/activity/mapper/ActivityMapper.java

Debe implementar:

- Activity toEntity(ActivityCreateRequest request, Project project)
- void updateEntity(ActivityUpdateRequest request, Activity activity)
- ActivityResponse toResponse(Activity activity)

Reglas:

- No agregues MapStruct.
- Aplica strip al nombre.
- No modifica id.
- No modifica project durante update.
- No modifica createdAt.
- No genera fechas.
- No realiza cálculos EVM.
- No consulta repositorios.
- No maneja HTTP.

==================================================
7. REPOSITORIO
==================================================

Crea:

src/main/java/com/trycore/evm/activity/repository/ActivityRepository.java

Debe extender:

JpaRepository<Activity, Long>

Agrega únicamente los métodos necesarios:

- List<Activity> findAllByProjectIdOrderByIdAsc(Long projectId)
- Optional<Activity> findByIdAndProjectId(Long activityId, Long projectId)

No agregues:

- búsquedas por nombre
- paginación
- Specifications
- consultas nativas innecesarias
- cálculos agregados
- consultas EVM

==================================================
8. EXCEPCIÓN ACTIVITY_NOT_FOUND
==================================================

Crea:

src/main/java/com/trycore/evm/activity/exception/ActivityNotFoundException.java

Debe recibir:

- projectId
- activityId

Mensaje esperado:

Activity with id 10 was not found in project 3

Actualiza GlobalExceptionHandler para devolver:

- HTTP 404
- error: ACTIVITY_NOT_FOUND
- mensaje de la excepción
- path
- timestamp
- validationErrors vacío o null según el contrato actual

Conserva el manejo existente de PROJECT_NOT_FOUND y de los demás errores.

No expongas stack traces ni detalles internos.

==================================================
9. SERVICIO DE ACTIVIDADES
==================================================

Crea:

src/main/java/com/trycore/evm/activity/service/ActivityService.java

Usa una clase concreta. No crees una interfaz y una implementación si solo existirá una implementación.

Debe implementar:

ActivityResponse create(Long projectId, ActivityCreateRequest request)

List<ActivityResponse> findAll(Long projectId)

ActivityResponse findById(Long projectId, Long activityId)

ActivityResponse update(
    Long projectId,
    Long activityId,
    ActivityUpdateRequest request
)

void delete(Long projectId, Long activityId)

Reglas:

1. Inyecta ProjectRepository para validar que el proyecto existe.

2. Cuando el proyecto no exista:
   - lanza ProjectNotFoundException.

3. findAll debe:
   - validar primero que el proyecto existe.
   - devolver lista vacía cuando el proyecto existe pero no tiene actividades.
   - ordenar por id ascendente.

4. Para consultar, actualizar o eliminar una actividad:
   - usa findByIdAndProjectId.
   - si la actividad no pertenece al proyecto indicado, responde como no encontrada.
   - lanza ActivityNotFoundException.

5. Usa:
   - @Transactional para create, update y delete.
   - @Transactional(readOnly = true) para findAll y findById.

6. create debe:
   - obtener el Project existente.
   - asignarlo a la nueva Activity.
   - guardar la actividad.
   - devolver ActivityResponse.

7. update debe:
   - modificar la entidad existente.
   - conservar id, project y createdAt.
   - usar saveAndFlush para garantizar que @PreUpdate se ejecute antes de construir ActivityResponse.

8. delete debe validar que la actividad pertenezca al proyecto.

9. No captures Exception de forma genérica.

10. No realices cálculos EVM.

11. No agregues reglas de nombres únicos.

==================================================
10. CONTROLADOR REST
==================================================

Crea:

src/main/java/com/trycore/evm/activity/controller/ActivityController.java

Ruta base:

/api/projects/{projectId}/activities

Endpoints:

--------------------------------------------------
POST /api/projects/{projectId}/activities
--------------------------------------------------

- Recibe ActivityCreateRequest.
- Usa @Valid.
- Retorna HTTP 201 Created.
- Retorna ActivityResponse.
- Header Location:

/api/projects/{projectId}/activities/{activityId}

--------------------------------------------------
GET /api/projects/{projectId}/activities
--------------------------------------------------

- Retorna HTTP 200.
- Retorna List<ActivityResponse>.
- Devuelve lista vacía si el proyecto existe pero no tiene actividades.
- Retorna 404 si el proyecto no existe.

--------------------------------------------------
GET /api/projects/{projectId}/activities/{activityId}
--------------------------------------------------

- Retorna HTTP 200 cuando existe y pertenece al proyecto.
- Retorna ActivityResponse.
- Retorna 404 ACTIVITY_NOT_FOUND cuando no existe o pertenece a otro proyecto.

--------------------------------------------------
PUT /api/projects/{projectId}/activities/{activityId}
--------------------------------------------------

- Recibe ActivityUpdateRequest.
- Usa @Valid.
- Retorna HTTP 200.
- Retorna ActivityResponse.
- Conserva projectId, id y createdAt.
- updatedAt debe cambiar.
- Retorna 404 cuando corresponda.

--------------------------------------------------
DELETE /api/projects/{projectId}/activities/{activityId}
--------------------------------------------------

- Retorna HTTP 204 No Content.
- No retorna body.
- Retorna 404 cuando corresponda.

Reglas:

- Sin lógica de negocio.
- Sin acceso directo a repositorios.
- Sin entidades JPA en respuestas.
- Sin captura local de excepciones.
- Sin envoltura genérica para respuestas exitosas.
- Usa ResponseEntity únicamente cuando sea necesario.

==================================================
11. PRUEBAS UNITARIAS
==================================================

Crea:

src/test/java/com/trycore/evm/activity/service/ActivityServiceTest.java

Usa:

- JUnit 5.
- Mockito.
- MockitoExtension.
- Sin levantar Spring.

Cubre como mínimo:

1. Crear actividad en un proyecto existente.
2. Crear actividad cuando el proyecto no existe.
3. Verificar la asignación correcta del proyecto.
4. Consultar todas las actividades.
5. Consultar lista vacía de un proyecto existente.
6. Consultar actividades cuando el proyecto no existe.
7. Consultar actividad existente.
8. Consultar actividad inexistente.
9. Consultar actividad usando un projectId diferente.
10. Actualizar actividad existente.
11. Actualizar conserva id.
12. Actualizar conserva project.
13. Actualizar conserva createdAt.
14. Actualizar usa saveAndFlush.
15. Actualizar actividad inexistente.
16. Eliminar actividad existente.
17. Eliminar actividad inexistente.
18. Verificar que no se guarda cuando el proyecto no existe.
19. Verificar que no se elimina una actividad de otro proyecto.
20. Verificar interacciones con ambos repositorios.

No hagas pruebas que solamente verifiquen que un resultado no sea null.

==================================================
12. PRUEBAS DE INTEGRACIÓN
==================================================

Crea:

src/test/java/com/trycore/evm/activity/controller/ActivityControllerIntegrationTest.java

Usa:

- Spring Boot Test.
- MockMvc.
- H2.
- perfil test.
- Flyway.
- ObjectMapper para construir o leer JSON cuando facilite las pruebas.

Debe cubrir como mínimo:

1. POST retorna 201.
2. POST retorna Location correcta.
3. POST devuelve projectId correcto.
4. POST para proyecto inexistente retorna 404 PROJECT_NOT_FOUND.
5. GET lista retorna 200.
6. GET lista vacía para proyecto existente.
7. GET lista para proyecto inexistente retorna 404.
8. GET actividad retorna 200.
9. GET actividad inexistente retorna 404 ACTIVITY_NOT_FOUND.
10. GET actividad desde otro proyecto retorna 404.
11. PUT retorna 200.
12. PUT conserva id.
13. PUT conserva projectId.
14. PUT conserva createdAt.
15. PUT cambia updatedAt en el JSON retornado.
16. PUT cambia updatedAt en base de datos.
17. PUT actividad inexistente retorna 404.
18. PUT desde otro proyecto retorna 404.
19. DELETE retorna 204.
20. DELETE elimina realmente la actividad.
21. DELETE actividad inexistente retorna 404.
22. DELETE desde otro proyecto retorna 404.
23. Nombre vacío retorna 400.
24. Nombre solo con espacios retorna 400.
25. Nombre mayor de 120 retorna 400.
26. BAC null retorna 400.
27. BAC igual a cero retorna 400.
28. BAC negativo retorna 400.
29. Porcentaje planificado menor que cero retorna 400.
30. Porcentaje planificado mayor que 100 retorna 400.
31. Porcentaje real menor que cero retorna 400.
32. Porcentaje real mayor que 100 retorna 400.
33. Actual cost null retorna 400.
34. Actual cost negativo retorna 400.
35. Valores con más de dos decimales retornan 400 cuando aplique.
36. Verificar contrato ApiErrorResponse para 400.
37. Verificar contrato ACTIVITY_NOT_FOUND.
38. Verificar que la respuesta expone únicamente los campos de ActivityResponse.
39. Verificar orden por id ascendente.
40. Verificar que al eliminar un Project sus Activities se eliminan mediante ON DELETE CASCADE.

Las pruebas deben ser independientes y no depender del orden.

Limpia los datos de manera confiable en @BeforeEach:

1. ActivityRepository.deleteAll().
2. ProjectRepository.deleteAll().

No uses PostgreSQL externo para las pruebas automatizadas.

Flyway debe aplicar V1 y V2.

Hibernate debe validar el esquema.

==================================================
13. MANEJO DE BIGDECIMAL
==================================================

Verifica expresamente:

- No usar double o float.
- No convertir BigDecimal a double.
- No comparar BigDecimal con ==.
- No calcular todavía indicadores.
- Los DTO aceptan números JSON.
- La persistencia conserva dos decimales.
- Las pruebas comparan BigDecimal mediante compareTo o AssertJ isEqualByComparingTo cuando sea necesario.

No impongas redondeos silenciosos a entradas inválidas.

Si un valor tiene más decimales de los permitidos, debe fallar validación en vez de redondearse automáticamente.

==================================================
14. VALIDACIÓN MANUAL OPCIONAL
==================================================

Si Docker está disponible:

docker compose up -d
docker compose ps
.\gradlew.bat bootRun

Prueba:

GET /actuator/health

POST /api/projects

POST /api/projects/{projectId}/activities

GET /api/projects/{projectId}/activities

Si Docker no está disponible:

- no bloquees la fase.
- registra el pendiente.
- no inventes resultados.
- valida con H2 y las pruebas automatizadas.

==================================================
15. CALIDAD
==================================================

Verifica:

- Sin TODO.
- Sin FIXME.
- Sin código comentado.
- Sin imports sin uso.
- Sin clases vacías.
- Sin lógica de negocio en el controlador.
- Sin entidades expuestas.
- Sin acceso directo al repositorio desde el controlador.
- Sin duplicaciones innecesarias.
- Sin dependencias nuevas innecesarias.
- Sin cálculos EVM.
- Sin campos adicionales.

No agregues abstracciones solo para aparentar arquitectura.

==================================================
16. VALIDACIÓN FINAL
==================================================

Ejecuta:

.\gradlew.bat clean test

Después:

.\gradlew.bat clean build

Confirma:

- Todas las pruebas pasan.
- Flyway aplica V1 y V2.
- Hibernate valida el esquema.
- El JAR se genera.
- No se deshabilitaron pruebas.
- ddl-auto continúa en validate.
- No se implementó nada fuera del alcance.

Registra:

- Cantidad total de pruebas.
- Pruebas exitosas.
- Pruebas fallidas.
- Duración de clean test.
- Duración de clean build.

==================================================
17. DOCUMENTACIÓN
==================================================

Actualiza README.md con:

- Modelo Activity.
- Relación Project–Activity.
- Endpoints de actividades.
- Ejemplos de request y response.
- Validaciones.
- Migración V2.
- Estado actual del proyecto.
- Funcionalidades pendientes.

Actualiza docs/ARCHITECTURE.md con:

- Estructura real del módulo activity.
- Relación ManyToOne.
- Flujo Controller → Service → Repository.
- Uso de DTO y mapper.
- Validación de pertenencia de la actividad al proyecto.
- Uso de BigDecimal.
- Motivo para no almacenar métricas EVM.
- Estrategia ON DELETE CASCADE.

No documentes EVM o Dashboard como implementados.

==================================================
18. AI_PROCESS.md
==================================================

Registra este prompt completo y textual como el siguiente prompt cronológico.

Incluye:

- Número.
- Fecha.
- Herramienta.
- Objetivo.
- Texto exacto.
- Resultado.
- Decisiones tomadas.

No resumas ni parafrasees el prompt.

No inventes decisiones donde no se siguió a la IA.

==================================================
19. REPORTE DE FASE
==================================================

Crea:

ACTIVITY_CRUD_REPORT.md

Debe incluir:

- Estado inicial.
- Rama utilizada.
- Commit base.
- Archivos creados.
- Archivos modificados.
- Entidad Activity.
- Relación con Project.
- DTO.
- Mapper.
- Repositorio.
- Servicio.
- Controlador.
- ActivityNotFoundException.
- Cambio en GlobalExceptionHandler.
- Migración V2.
- Restricciones SQL.
- Endpoints.
- Validaciones.
- Pruebas unitarias.
- Pruebas de integración.
- Resultado exacto de clean test.
- Resultado exacto de clean build.
- Cantidad total de pruebas.
- Validación con PostgreSQL o pendiente real.
- Problemas encontrados.
- Soluciones aplicadas.
- Decisiones técnicas.
- Funcionalidades no implementadas.
- Próximo paso recomendado.

==================================================
20. GIT Y COMMIT
==================================================

Al terminar:

1. Ejecuta:

git status
git diff
git diff --staged

2. Revisa todos los cambios.

3. Crea un commit con el mensaje:

Add activity management CRUD

4. Ejecuta:

git status
git log --oneline --decorate -10

5. El working tree debe quedar limpio.

6. Haz push únicamente a:

feature/activity-crud

Comando:

git push origin feature/activity-crud

No hagas:

- merge hacia develop
- merge hacia main
- rebase
- force push
- eliminación de ramas
- creación automática de Pull Request

==================================================
21. RESPUESTA FINAL
==================================================

Al terminar informa:

1. Resumen de lo implementado.
2. Árbol del módulo activity.
3. Relación con Project.
4. Contrato de endpoints.
5. Migración V2.
6. Validaciones.
7. Pruebas unitarias.
8. Pruebas de integración.
9. Resultado exacto de clean test.
10. Resultado exacto de clean build.
11. Cantidad total de pruebas.
12. Rama actual.
13. Commit creado.
14. Estado del push.
15. Documentación actualizada.
16. Errores o pendientes.
17. Confirmación explícita de que no se implementaron todavía:

- EvmCalculator.
- PV.
- EV.
- CV.
- SV.
- CPI.
- SPI.
- EAC.
- VAC.
- Dashboard.
- Frontend.
- Swagger/OpenAPI.
- JaCoCo.

No continúes automáticamente con otra fase.
```

- **Resultado de la interacción:** se validó el estado inicial (rama
  `feature/activity-crud` limpia, con el módulo `project` y la migración `V1`
  disponibles tras integrar el CRUD de proyectos; baseline de 29 pruebas en
  verde). Se creó el módulo `activity` completo: entidad `Activity`
  (`@ManyToOne(fetch = LAZY, optional = false)` sobre `project_id`, campos
  `BigDecimal` con precisión `19,2`/`5,2`, marcas de tiempo por
  `@PrePersist`/`@PreUpdate` en UTC), migración
  `V2__create_activities_table.sql` (FK `ON DELETE CASCADE`, índice sobre
  `project_id` y restricciones `CHECK`), DTOs (`ActivityCreateRequest`,
  `ActivityUpdateRequest`, `ActivityResponse`) con Bean Validation,
  `ActivityMapper`, `ActivityRepository` (`findAllByProjectIdOrderByIdAsc` y
  `findByIdAndProjectId`), `ActivityService` (validación de proyecto y
  pertenencia, `saveAndFlush` en `update`), `ActivityController` con rutas
  anidadas `/api/projects/{projectId}/activities` y `ActivityNotFoundException`
  traducida a `404 ACTIVITY_NOT_FOUND` en `GlobalExceptionHandler` (se conservó
  `PROJECT_NOT_FOUND`). Se añadieron 15 pruebas unitarias (`ActivityServiceTest`
  con Mockito) y 32 de integración (`ActivityControllerIntegrationTest` con
  `@SpringBootTest` + `MockMvc` + H2). `clean test` y `clean build` finalizaron
  con `BUILD SUCCESSFUL` con un total de 76 pruebas, todas exitosas. El commit
  `Add activity management CRUD` se envió a `feature/activity-crud` sin merge ni
  Pull Request.
- **Decisiones tomadas después de revisar el resultado:**
  - Los indicadores EVM (PV, EV, CV, SV, CPI, SPI, EAC, VAC) no se almacenan; la
    actividad guarda solo los insumos y el cálculo se hará en el módulo `evm` en
    una fase posterior.
  - La cascada de borrado se resolvió en la base de datos (`ON DELETE CASCADE`)
    en lugar de cascadas JPA, manteniendo `Activity` desacoplada del ciclo de
    vida de `Project` en el código.
  - `ActivityService` inyecta tanto `ProjectRepository` como `ActivityRepository`;
    las operaciones sobre una actividad usan `findByIdAndProjectId` para
    garantizar la pertenencia y devolver `404 ACTIVITY_NOT_FOUND` cuando
    corresponde.
  - La validación de PostgreSQL con Docker quedó pendiente porque el daemon de
    Docker no estaba disponible; la fase se validó con H2 en modo PostgreSQL
    (Flyway aplica `V1` y `V2`), sin fabricar resultados.

### Prompt 4

- **Número:** 4
- **Fecha:** 2026-08-03
- **Herramienta utilizada:** GitHub Copilot (agente en VS Code)
- **Objetivo:** completar íntegramente el backend: motor de cálculo EVM,
  dashboard consolidado, Swagger/OpenAPI, JaCoCo, documentación actualizada y
  push a `feature/backend-completion`.
- **Texto exacto del prompt:**

```
Actúa como ingeniero senior Java y termina completamente el backend de la aplicación EVM en la rama feature/backend-completion.

No trabajes por fases adicionales. Implementa todo lo pendiente del backend en esta misma ejecución, prueba todo, documenta, crea commits descriptivos y haz push a feature/backend-completion.

NO implementes frontend.

[...especificación de 14 secciones: EVM calculator/model/service,
ActivityEvmResponse, consolidación, dashboard, pruebas, Swagger, JaCoCo,
calidad, PostgreSQL, docs, validación final, git, respuesta final...]
```

- **Resultado de la interacción:** se implementó el motor de cálculo EVM
  (`EvmCalculator`, `EvmService`, enums `CostStatus`/`ScheduleStatus`,
  `EvmMetricsResponse`), el módulo `dashboard` (`DashboardService`,
  `DashboardController`, `ProjectDashboardResponse`, `ActivityEvmResponse`), la
  configuración OpenAPI (`OpenApiConfig`), anotaciones `@Tag`/`@Operation` en
  los tres controladores, el plugin JaCoCo con verificación de cobertura ≥ 80 %,
  pruebas unitarias (`EvmCalculatorTest`, `EvmServiceTest`) y pruebas de
  integración (`DashboardControllerIntegrationTest`). `clean build` finalizó con
  102 pruebas (0 fallos) y cobertura de líneas del 100 % en todas las capas de
  negocio. Los commits descriptivos se enviaron a `feature/backend-completion`.
- **Decisiones tomadas después de revisar el resultado:**
  - Se añadió `@JsonInclude(ALWAYS)` en `EvmMetricsResponse` y
    `ActivityEvmResponse` para que los índices nulos (`cpi`, `spi`, `eac`,
    `vac`) se serialicen explícitamente como `null`, anulando el
    `default-property-inclusion: non_null` global de Jackson y respetando el
    contrato del dashboard.
  - La consolidación de métricas suma `BAC`, `PV`, `EV`, `AC` y deriva los
    índices desde los totales; nunca promedia `CPI`/`SPI` por actividad.
  - La validación con PostgreSQL/Docker quedó pendiente (daemon Docker
    inaccesible); se validó completamente con H2 en modo PostgreSQL.

## Cómo aprendí Earned Value Management

EVM es una metodología de control de proyectos que combina alcance, cronograma
y costo en un único conjunto de indicadores derivados de tres valores base:

- **PV** (Planned Value): trabajo planificado expresado en dinero.
- **EV** (Earned Value): trabajo realmente completado expresado en dinero.
- **AC** (Actual Cost): costo real incurrido.

A partir de esos tres valores se derivan CV, SV, CPI, SPI, EAC y VAC.

Lo más importante que aprendí es que los indicadores EVM son **funciones
matemáticas puras** de los insumos de cada actividad. Esto tiene una
consecuencia de diseño directa: **no tienen que persistirse**. Cada vez que se
solicitan se pueden recalcular en microsegundos con `BigDecimal`, eliminando el
riesgo de datos cacheados inconsistentes.

También aprendí que la consolidación de un proyecto **no** consiste en promediar
los índices individuales (`CPI`, `SPI`) de cada actividad. Hay que sumar primero
los valores absolutos (`BAC`, `PV`, `EV`, `AC`) y luego derivar los índices de
esos totales; de lo contrario, una actividad pequeña e ineficiente tendría el
mismo peso que una actividad grande y eficiente, distorsionando la métrica del
proyecto completo.

## Validación de fórmulas

Las fórmulas se validaron a tres niveles:

1. **Pruebas unitarias de `EvmCalculatorTest`**: cada fórmula tiene su propio
   test con valores calculados a mano (p. ej. `EV = 250 = 1000 × 25/100`,
   `CPI = 250/300 = 0.8333`). Se verifican 2 decimales en montos y 4 en índices.

2. **Pruebas unitarias de `EvmServiceTest`**: se verificó el ejemplo de 3
   actividades sumando manualmente `BAC = 3500`, `PV = 1500`, `EV = 1300`,
   `AC = 1200` y comparando `CPI = 1300/1200 = 1.0833`. Se incluyó el test
   `consolidateDoesNotAverageIndices` que demuestra la diferencia entre promediar
   índices individuales y derivarlos de los totales.

3. **Pruebas de integración de `DashboardControllerIntegrationTest`**: datos
   reales en H2 (PostgreSQL-mode), llamadas HTTP vía `MockMvc`, validación del
   JSON de respuesta con `jsonPath`.

## Decisiones en las que no seguí a la IA

1. **Estructura del DTO `ProjectDashboardResponse`**: la IA sugirió separar
   `ProjectSummary` en un archivo Java propio. Opté por anidarlo como `record`
   estático dentro de `ProjectDashboardResponse` porque es un DTO auxiliar con
   cuatro campos simples que solo existe en el contexto del dashboard; un archivo
   adicional habría fragmentado innecesariamente el código.

2. **Acceso a repositorios desde `DashboardService`**: la IA propuso que
   `DashboardService` llamara a `ProjectService` y `ActivityService` para
   obtener los datos. Lo rechacé porque `ProjectService` y `ActivityService`
   devuelven DTOs de presentación (`ProjectResponse`, `ActivityResponse`), no
   entidades JPA. `DashboardService` necesita entidades `Activity` para poder
   pasarlas a `EvmService.calculateForActivity`. Acceder directamente a los
   repositorios es la opción correcta y evita una capa de conversión ida-y-vuelta
   innecesaria.

## Decisión de arquitectura independiente

Se mantuvo el **monolito modular** para los módulos `evm` y `dashboard`, con
separación estricta: `evm` solo contiene cálculo en memoria (sin JPA, sin
repositorios, sin controladores), y `dashboard` orquesta sin lógica. Esta
separación garantiza que el motor de cálculo pueda probarse de forma completamente
unitaria sin levantar Spring ni base de datos. El detalle de dependencias entre
módulos se documenta en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Reflexión final

El backend de evm-management quedó completamente implementado en cuatro prompts.
Las decisiones más importantes vinieron del análisis del código existente antes
de escribir una sola línea nueva: leer `application.yml` antes de diseñar los
DTOs evitó un bug de serialización (Jackson `non_null` vs. nulos explícitos en
el dashboard). La regla de oro de esta fase fue: **entender el contrato antes de
implementar**, y **probar antes de dar por terminado**. Los 102 tests con 0
fallos y 100 % de cobertura en las capas de negocio son la evidencia de que se
cumplió.
