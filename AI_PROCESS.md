# AI Process

## Información del ejercicio

- **Proyecto:** evm-management
- **Objetivo:** aplicación de gestión de proyectos con indicadores Earned Value
  Management (EVM).
- **Fase actual:** configuración y estructura inicial (base técnica del
  backend). No se implementa dominio funcional todavía.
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
