<!-- GSD:project-start source:PROJECT.md -->
## Project

**SchnitzelTourney**

A lightweight, Docker-based web application for building and managing tournament brackets. It provides an admin section for managing users, skills, and tournaments, a multi-language interface (German/English), and multiple bracket assignment strategies (random, skill-based, streak-based). Authentication scaffolding is prepared but not enforced for v1.

**Core Value:** Users can quickly create tournaments, assign participants, generate brackets with smart seeding strategies, and track results — all through a clean API-driven interface.

### Constraints

- **Database**: MariaDB — user-specified, with dedicated Docker service and volume
- **Deployment**: Docker Compose — all services containerized
- **Auth**: Prepare login infrastructure but skip enforcement — enables future activation without rearchitecting
- **Languages**: German and English as defaults, system must support adding more
- **LAN Access**: App runs on laptop/PC via Docker, must be accessible from phones and other devices on same network — requires port forwarding documentation
<!-- GSD:project-end -->

<!-- GSD:stack-start source:research/STACK.md -->
## Technology Stack

## Decision Framework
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
#### Why NOT Spring Boot 4.0
#### Why NOT Quarkus/Micronaut
### Database
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| MariaDB | 11.4 LTS | Primary database | User-specified constraint. Use the LTS tag (`mariadb:lts`) for stability. 11.4 is the current long-term support release. |
| MariaDB Connector/J | 3.4.x | JDBC driver | Official MariaDB JDBC driver. Spring Boot auto-configures with `org.mariadb.jdbc:mariadb-java-client`. |
| Flyway | 10.x (bundled) | Schema migrations | Spring Boot 3.5.x bundles Flyway and auto-configures it. Versioned SQL migrations in `db/migration/`. Supports MariaDB natively via `flyway-mysql` module. |
### Frontend: Vue 3 + Vite
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Vue.js | 3.5.x | UI framework | Best balance of simplicity and interactivity for a small team. Gentle learning curve, excellent docs, Single File Components. The project needs searchable dropdowns, image previews, inline creation -- Vue handles this cleanly without React's complexity overhead. |
| Vite | 6.x | Build tool | Fast dev server with HMR, optimized production builds. Standard Vue build tool. |
| Vue Router | 4.x | Client routing | SPA navigation between Admin, Tourneys, Records sections. |
| Pinia | 2.x | State management | Lightweight, TypeScript-friendly store. Replaces Vuex as the official Vue state solution. |
| vue-i18n | 10.x | Frontend i18n | Official Vue i18n plugin. Loads translation keys from the API, supports German/English with dynamic locale switching. |
| TypeScript | 5.x | Type safety | Catch errors at compile time. Vue 3 has first-class TypeScript support. |
#### Why NOT Thymeleaf + HTMX
#### Why NOT React
### Infrastructure
| Technology | Version | Purpose | Why |
|------------|---------|---------|-----|
| Docker | 24+ | Containerization | Project constraint. Multi-stage builds for both backend and frontend. |
| Docker Compose | 3.8+ spec | Service orchestration | Defines backend, frontend (nginx), and MariaDB services with volumes and networking. |
| Nginx | 1.27-alpine | Frontend serving + reverse proxy | Serves Vue SPA static files, proxies `/api/*` to the Spring Boot backend. Single entry point. |
| Eclipse Temurin | 21-jre-alpine | Backend container base | Official OpenJDK distribution. Alpine variant for small image size (~180MB vs ~400MB for full). |
| Node 22 Alpine | 22-alpine | Frontend build stage | Multi-stage Docker build: Node builds the Vue app, then the dist is copied to Nginx. Not in the final image. |
### Supporting Libraries
| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| MapStruct | 1.6.x | DTO-Entity mapping | All controller/service boundaries. Compile-time code generation, no reflection overhead. Catches mapping errors at build time. |
| Lombok | 1.18.x | Boilerplate reduction | Entity/DTO classes. Generates getters, setters, builders, constructors. |
| SpringDoc OpenAPI | 2.7.x | API documentation | Auto-generates OpenAPI 3.0 spec from Spring controllers. Swagger UI at `/swagger-ui.html`. |
| JUnit 5 | 5.11.x (bundled) | Testing | All unit and integration tests. Bundled with Spring Boot. |
| Testcontainers | 1.20.x | Integration testing | Spin up real MariaDB in Docker for repository tests. No H2 compatibility hacks. |
| Jackson | 2.18.x (bundled) | JSON serialization | Bundled with Spring Boot 3.5.x. Handles all REST API JSON. |
#### Why MapStruct over ModelMapper
### i18n Architecture
| Component | Technology | Purpose |
|-----------|-----------|---------|
| Backend translations | Spring MessageSource | API error messages, server-side validation messages. Properties files per locale (`messages_de.properties`, `messages_en.properties`). |
| Frontend translations | vue-i18n + DB-backed keys | UI labels and text. Translation keys stored in MariaDB, served via REST endpoint, cached by vue-i18n. Admin can manage translations through CRUD UI. |
| Locale resolution | Accept-Language header | API consumers send `Accept-Language: de` or `Accept-Language: en`. Spring `AcceptHeaderLocaleResolver` handles it. |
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
## Docker Compose Outline
## Installation / Bootstrap
# Backend (Spring Initializr or manual)
# Dependencies: spring-boot-starter-web, spring-boot-starter-data-jpa,
#               spring-boot-starter-validation, spring-boot-starter-actuator,
#               flyway-core, flyway-mysql, mariadb-java-client,
#               springdoc-openapi-starter-webmvc-ui, lombok, mapstruct
# Frontend
## Key Version Pins (pom.xml)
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
<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->
## Conventions

Conventions not yet established. Will populate as patterns emerge during development.
<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->
## Architecture

Architecture not yet mapped. Follow existing patterns found in the codebase.
<!-- GSD:architecture-end -->

<!-- GSD:workflow-start source:GSD defaults -->
## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:
- `/gsd:quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd:debug` for investigation and bug fixing
- `/gsd:execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->



<!-- GSD:profile-start -->
## Developer Profile

> Profile not yet configured. Run `/gsd:profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
