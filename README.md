# evm-management

Sistema de gestión de proyectos con indicadores **Earned Value Management (EVM)**.

## Objetivo general

Proveer una plataforma para planificar proyectos y sus actividades y calcular
indicadores EVM (PV, EV, AC, CV, SV, CPI, SPI, EAC, ETC, VAC, entre otros) que
permitan monitorear el desempeño en costo y cronograma.

> **Estado actual:** solo se ha preparado la **base técnica** del backend. El
> dominio funcional (proyectos, actividades, cálculo EVM, dashboard y frontend)
> **todavía no está implementado**.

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
PostgreSQL externa.

## Estructura prevista

La arquitectura objetivo (monolito modular por funcionalidad) se documenta en
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). En esta fase solo existen las
clases compartidas mínimas necesarias para que la base compile y arranque.

## Estado actual del desarrollo

- [x] Configuración e infraestructura base del backend.
- [x] Manejo global de errores REST.
- [x] Configuración de PostgreSQL, Flyway y Actuator.
- [ ] CRUD de proyectos.
- [ ] CRUD de actividades.
- [ ] Cálculo de indicadores EVM.
- [ ] Dashboard.
- [ ] Frontend.
