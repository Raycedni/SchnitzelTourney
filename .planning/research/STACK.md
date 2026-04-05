# Technology Stack

**Project:** SchnitzelTourney
**Researched:** 2026-04-05

## Decision Framework

The project requires: OOP-based bracket strategies, RESTful API, Docker with MariaDB, multi-language support (DE/EN), admin CRUD, interactive UI (searchable dropdowns, image previews, inline creation). The stack must be straightforward, well-documented, and containerize cleanly.

## Recommended Stack

### Backend: Spring Boot 3.5.x on Java 21

| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Java (Eclipse Temurin) | 21 LTS | Runtime | LTS release with virtual threads, pattern matching, records. Java 25 is too new for broad tooling support. Java 21 is the sweet spot. |
| Spring Boot | 3.5.9 | Application framework | Mature, massive ecosystem, excellent MariaDB/Docker/i18n support. Spring Boot 4.0 exists but was released Nov 2025 -- only 5 months old with ongoing migration edge cases (Jackson 3 changes, Flyway starter restructure). For a greenfield project shipping fast, 3.5.x is battle-tested and supported through June 2026, with a clean upgrade path to 4.0 later. |
| Spring Web MVC | (bundled) | REST controllers | Standard REST API layer. No need for WebFlux -- this is a synchronous CRUD app. |
| Spring Data JPA | (bundled) | Data access | Repository pattern with JPA, eliminates boilerplate queries. |
| Hibernate | 6.6.x (bundled) | ORM | Default JPA provider in Spring Boot 3.5.x. Mature MariaDB dialect support. |
| Spring Validation | (bundled) | Input validation | Bean validation with Jakarta annotations (@NotNull, @Size, etc.). |
| Spring Boot Actuator | (bundled) | Health checks | Docker health checks, readiness/liveness probes. |

**Confidence: HIGH** -- Spring Boot 3.5.x with Java 21 is the most well-documented, battle-tested combination for this type of application. Verified via Spring official docs and release notes.

#### Why NOT Spring Boot 4.0

Spring Boot 4.0 (released Nov 2025) requires the new `spring-boot-starter-flyway` instead of auto-configuring from `flyway-core`, uses Jackson 3 with breaking serialization changes, and has a restructured module system (70+ starters). For a greenfield project that wants to ship, these migration-edge quirks slow you down for zero benefit. Upgrade to 4.0 when the project is stable and 4.0.x has had a year of patches.

#### Why NOT Quarkus/Micronaut

This is a single-container tournament app, not a serverless microservices fleet. Spring Boot's cold start time is irrelevant when the container runs 24/7. The ecosystem depth (tutorials, Stack Overflow answers, library compatibility) for Spring Boot dwarfs alternatives.

### Database

| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| MariaDB | 11.4 LTS | Primary database | User-specified constraint. Use the LTS tag (`mariadb:lts`) for stability. 11.4 is the current long-term support release. |
| MariaDB Connector/J | 3.4.x | JDBC driver | Official MariaDB JDBC driver. Spring Boot auto-configures with `org.mariadb.jdbc:mariadb-java-client`. |
| Flyway | 10.x (bundled) | Schema migrations | Spring Boot 3.5.x bundles Flyway and auto-configures it. Versioned SQL migrations in `db/migration/`. Supports MariaDB natively via `flyway-mysql` module. |

**Confidence: HIGH** -- MariaDB is a project constraint. Flyway is the standard migration tool for Spring Boot (bundled, auto-configured).

### Frontend: Vue 3 + Vite

| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Vue.js | 3.5.x | UI framework | Best balance of simplicity and interactivity for a small team. Gentle learning curve, excellent docs, Single File Components. The project needs searchable dropdowns, image previews, inline creation -- Vue handles this cleanly without React's complexity overhead. |
| Vite | 6.x | Build tool | Fast dev server with HMR, optimized production builds. Standard Vue build tool. |
| Vue Router | 4.x | Client routing | SPA navigation between Admin, Tourneys, Records sections. |
| Pinia | 2.x | State management | Lightweight, TypeScript-friendly store. Replaces Vuex as the official Vue state solution. |
| vue-i18n | 10.x | Frontend i18n | Official Vue i18n plugin. Loads translation keys from the API, supports German/English with dynamic locale switching. |
| TypeScript | 5.x | Type safety | Catch errors at compile time. Vue 3 has first-class TypeScript support. |

**Confidence: MEDIUM-HIGH** -- Vue 3 is well-established for this use case. The frontend framework choice is somewhat subjective, but Vue's simplicity-to-power ratio is ideal for an admin-heavy tournament app.

#### Why NOT Thymeleaf + HTMX

The project explicitly calls for a "RESTful API backend" as a standalone requirement, and the UI needs (searchable dropdowns with image previews, inline entity creation, bracket interaction) benefit from a proper component model. Thymeleaf + HTMX works great for simpler CRUD but gets awkward for interactive bracket visualizations and complex form widgets. A decoupled frontend also means the API is independently testable and reusable.

#### Why NOT React

React is overkill for this project size. More boilerplate, more decisions (state management, routing are not built-in), larger bundle. Vue's opinionated defaults (official router, official state management) mean fewer choices and faster development for a small team.

### Infrastructure

| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Docker | 24+ | Containerization | Project constraint. Multi-stage builds for both backend and frontend. |
| Docker Compose | 3.8+ spec | Service orchestration | Defines backend, frontend (nginx), and MariaDB services with volumes and networking. |
| Nginx | 1.27-alpine | Frontend serving + reverse proxy | Serves Vue SPA static files, proxies `/api/*` to the Spring Boot backend. Single entry point. |
| Eclipse Temurin | 21-jre-alpine | Backend container base | Official OpenJDK distribution. Alpine variant for small image size (~180MB vs ~400MB for full). |
| Node 22 Alpine | 22-alpine | Frontend build stage | Multi-stage Docker build: Node builds the Vue app, then the dist is copied to Nginx. Not in the final image. |

**Confidence: HIGH** -- Docker Compose with Nginx reverse proxy is the standard pattern for this architecture.

### Supporting Libraries

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| MapStruct | 1.6.x | DTO-Entity mapping | All controller/service boundaries. Compile-time code generation, no reflection overhead. Catches mapping errors at build time. |
| Lombok | 1.18.x | Boilerplate reduction | Entity/DTO classes. Generates getters, setters, builders, constructors. |
| SpringDoc OpenAPI | 2.7.x | API documentation | Auto-generates OpenAPI 3.0 spec from Spring controllers. Swagger UI at `/swagger-ui.html`. |
| JUnit 5 | 5.11.x (bundled) | Testing | All unit and integration tests. Bundled with Spring Boot. |
| Testcontainers | 1.20.x | Integration testing | Spin up real MariaDB in Docker for repository tests. No H2 compatibility hacks. |
| Jackson | 2.18.x (bundled) | JSON serialization | Bundled with Spring Boot 3.5.x. Handles all REST API JSON. |

**Confidence: HIGH** -- MapStruct and Lombok are industry standard for Spring Boot projects. Testcontainers is the modern best practice for database integration tests. SpringDoc is the maintained OpenAPI generator for Spring Boot 3.x.

#### Why MapStruct over ModelMapper

MapStruct generates plain Java code at compile time -- no reflection, no runtime surprises, easy to debug. ModelMapper uses reflection and reveals mapping errors only at runtime. For a project with many entities (User, Skill, Tournament, Bracket, Record), compile-time safety prevents subtle bugs.

### i18n Architecture

| Component | Technology | Purpose |
|-----------|-----------|---------|
| Backend translations | Spring MessageSource | API error messages, server-side validation messages. Properties files per locale (`messages_de.properties`, `messages_en.properties`). |
| Frontend translations | vue-i18n + DB-backed keys | UI labels and text. Translation keys stored in MariaDB, served via REST endpoint, cached by vue-i18n. Admin can manage translations through CRUD UI. |
| Locale resolution | Accept-Language header | API consumers send `Accept-Language: de` or `Accept-Language: en`. Spring `AcceptHeaderLocaleResolver` handles it. |

**Confidence: MEDIUM** -- The DB-backed translation key system for frontend strings is a project-specific requirement (admin CRUD for text constants). Spring's built-in MessageSource handles the backend side. The exact API contract for serving translation keys will need design during implementation.

## Alternatives Considered

| Category | Recommended | Alternative | Why Not |
|----------|-------------|-------------|---------|
| Backend framework | Spring Boot 3.5.x | Spring Boot 4.0.x | Too new (Nov 2025), Flyway/Jackson breaking changes, no benefit for this project |
| Backend framework | Spring Boot 3.5.x | Quarkus | Overkill optimization for a single-container app, smaller ecosystem |
| Java version | 21 LTS | 25 | Tooling support still maturing, 21 has everything needed |
| Frontend | Vue 3 | React 19 | More boilerplate, no official state/router, overkill for project size |
| Frontend | Vue 3 | Thymeleaf + HTMX | Insufficient for interactive bracket UI, searchable dropdowns, image previews |
| Frontend | Vue 3 | Svelte 5 | Smaller ecosystem, fewer component libraries, harder to hire for |
| ORM | Spring Data JPA | MyBatis | JPA's repository pattern is simpler for standard CRUD; MyBatis better for complex SQL |
| Migrations | Flyway | Liquibase | Flyway is simpler (plain SQL files), auto-configured in Spring Boot, sufficient for this schema |
| DTO mapping | MapStruct | ModelMapper | ModelMapper uses reflection, runtime errors, slower; MapStruct catches errors at compile time |
| API docs | SpringDoc OpenAPI | Springfox | Springfox is abandoned; SpringDoc is the active maintained library for Spring Boot 3.x |
| DB testing | Testcontainers | H2 in-memory | H2 has MariaDB compatibility gaps; Testcontainers runs real MariaDB for accurate tests |

## Project Structure

```
SchnitzelTourney/
  backend/
    src/main/java/com/schnitzeltourney/
      config/           # Spring configuration, security scaffolding, i18n
      controller/       # REST controllers
      dto/              # Request/response DTOs
      entity/           # JPA entities
      mapper/           # MapStruct mappers
      repository/       # Spring Data JPA repositories
      service/          # Business logic
      strategy/         # OOP bracket assignment strategies (Strategy pattern)
    src/main/resources/
      db/migration/     # Flyway SQL migrations
      messages_en.properties
      messages_de.properties
      application.yml
    Dockerfile
  frontend/
    src/
      components/       # Vue components
      views/            # Page-level components
      stores/           # Pinia stores
      i18n/             # vue-i18n setup, locale loading
      router/           # Vue Router config
      api/              # API client (fetch/axios wrappers)
    Dockerfile
  docker-compose.yml
  .env.example
```

## Docker Compose Outline

```yaml
services:
  db:
    image: mariadb:lts
    volumes:
      - mariadb_data:/var/lib/mysql
    environment:
      MARIADB_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
      MARIADB_DATABASE: schnitzeltourney
      MARIADB_USER: ${DB_USER}
      MARIADB_PASSWORD: ${DB_PASSWORD}
    healthcheck:
      test: ["CMD", "healthcheck.sh", "--connect", "--innodb_initialized"]
      interval: 10s
      retries: 5

  backend:
    build: ./backend
    depends_on:
      db:
        condition: service_healthy
    environment:
      SPRING_DATASOURCE_URL: jdbc:mariadb://db:3306/schnitzeltourney
      SPRING_DATASOURCE_USERNAME: ${DB_USER}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
    ports:
      - "8080:8080"

  frontend:
    build: ./frontend
    depends_on:
      - backend
    ports:
      - "80:80"

volumes:
  mariadb_data:
```

## Installation / Bootstrap

```bash
# Backend (Spring Initializr or manual)
# Dependencies: spring-boot-starter-web, spring-boot-starter-data-jpa,
#               spring-boot-starter-validation, spring-boot-starter-actuator,
#               flyway-core, flyway-mysql, mariadb-java-client,
#               springdoc-openapi-starter-webmvc-ui, lombok, mapstruct

# Frontend
npm create vue@latest frontend -- --typescript
cd frontend
npm install vue-router@4 pinia vue-i18n@10
npm install -D @types/node
```

## Key Version Pins (pom.xml)

```xml
<properties>
    <java.version>21</java.version>
    <mapstruct.version>1.6.3</mapstruct.version>
    <springdoc.version>2.7.0</springdoc.version>
</properties>
```

## Sources

- [Spring Boot releases](https://spring.io/blog/category/releases/) -- Spring Boot 3.5.9, 4.0.5 confirmed
- [Spring Boot 4.0 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Release-Notes) -- Breaking changes documented
- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) -- Flyway starter change
- [Spring Boot System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) -- Java 17 minimum for 4.0
- [MariaDB Docker Hub](https://hub.docker.com/_/mariadb) -- LTS tag, 11.4 LTS, 11.8.x latest
- [Flyway Release Notes](https://documentation.red-gate.com/fd/release-notes-for-flyway-engine-179732572.html) -- Version 11.8.0 latest
- [Spring Boot i18n docs](https://docs.spring.io/spring-boot/reference/features/internationalization.html) -- MessageSource configuration
- [htmx-spring-boot library](https://github.com/wimdeblauwe/htmx-spring-boot) -- Considered but not selected
- [MapStruct vs ModelMapper comparison](https://blog.stackademic.com/stop-using-modelmapper-heres-why-mapstruct-might-be-the-better-choice-in-2025-4d3002a1fa4e) -- Performance and safety comparison
