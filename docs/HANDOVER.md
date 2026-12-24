# Developer Portfolio – Project Handover

Context document for continuing development (with Claude or anyone else).
Last updated: 2026-12-24 — end of Phase 1.

## 1. Project overview

A full-stack developer portfolio showcasing profile, skills, experience, projects, education,
certifications and contact information. Goal: a production-quality application that demonstrates
backend engineering, REST API design, database design, Docker, frontend development and cloud
deployment, suitable for technical interviews and public deployment.

## 2. Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21, **Spring Boot 4.2.1**, Spring Web MVC, Spring Data JPA, Hibernate, Bean Validation, Maven |
| Database | PostgreSQL 17 (`portfolio_db`, user `portfolio_user`), **Flyway** migrations |
| Testing | JUnit 5, Mockito, AssertJ, MockMvc, **Testcontainers** (PostgreSQL 17) |
| DevOps | Docker Desktop, multi-stage Dockerfile, Docker Compose, Git/GitHub |
| Tools | IntelliJ IDEA Community, Postman / IntelliJ HTTP client, DBeaver |
| Frontend (planned) | Angular, TypeScript, HTML, CSS |
| Future | Spring Security + JWT, AWS (EC2/RDS/S3), GitHub Actions CI/CD |

> Spring Boot **4.x** (not 3.x): test annotations live in new packages, e.g.
> `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`, and Jackson 3 is used.
> Verify examples against Boot 4 before using them.

## 3. Project structure

```
developer-portfolio/
├── backend/portfolio-api/
│   ├── src/main/java/com/portfolio/portfolio_api/
│   │   ├── controller/        ProjectController
│   │   ├── service/           ProjectService
│   │   │   └── impl/          ProjectServiceImpl
│   │   ├── repository/        ProjectRepository
│   │   ├── entity/            Project
│   │   ├── dto/               ProjectMapper
│   │   │   ├── request/       ProjectRequest
│   │   │   └── response/      ProjectResponse, PagedResponse, ErrorResponse
│   │   ├── exception/         GlobalExceptionHandler, ResourceNotFoundException, InvalidRequestException
│   │   └── config/            (empty)
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/      V1__create_projects_table.sql
│   ├── src/test/java/...      unit, web-layer and integration tests
│   ├── infrastructure/docker-compose.yml
│   ├── Dockerfile, .dockerignore
│   ├── portfolio-api.http     manual API requests (IntelliJ HTTP client)
│   └── .env                   DB_PASSWORD only — git-ignored, never commit
├── frontend/                  (planned)
└── docs/HANDOVER.md           this file
```

## 4. Completed work

### Phase 1 – Projects API ✅

- **CRUD** under `/api/projects` (GET list, GET by id, POST, PUT, DELETE).
- **DTOs**: `ProjectRequest` / `ProjectResponse`, entity never exposed. `ProjectMapper` converts.
- **Validation** (`ProjectRequest`): title required ≤150; description ≤2000; technologies ≤500;
  `githubUrl` / `liveUrl` / `imageUrl` must be valid URLs ≤500 (optional).
- **Entity** (`Project`): `createdAt` is `updatable = false`; `updatedAt` set by `@PrePersist` / `@PreUpdate`.
- **Pagination & sorting** on `GET /api/projects`:

  | Param | Default | Rule |
  |---|---|---|
  | `page` | 0 | ≥ 0 |
  | `size` | 10 | 1–100 |
  | `sortBy` | createdAt | one of `id`, `title`, `createdAt` |
  | `direction` | desc | `asc` / `desc` |

  Rules are validated in `ProjectServiceImpl` and throw `InvalidRequestException` (→ 400).
  Response is a stable `PagedResponse<T>`: `content, page, size, totalElements, totalPages, first, last`.

- **Error handling** (`GlobalExceptionHandler`) — every error uses one `ErrorResponse` shape:
  `timestamp, status, error, message, path, fieldErrors` (fieldErrors only for validation).

  | Case | Status |
  |---|---|
  | Validation failure, bad param type, missing param, malformed JSON, `InvalidRequestException` | 400 |
  | `ResourceNotFoundException`, unknown endpoint | 404 |
  | Unsupported HTTP method | 405 |
  | Anything unexpected (logged server-side, generic message to client) | 500 |

- **Tests** — 28 passing, no local DB or `DB_PASSWORD` needed (Docker must be running):
  - `ProjectServiceImplTest` – Mockito unit tests (pagination rules, CRUD, not-found).
  - `GlobalExceptionHandlerTest` – `@WebMvcTest`, every error status and JSON shape.
  - `ProjectControllerIntegrationTest` – full stack against PostgreSQL via Testcontainers.
  - `PortfolioApiApplicationTests` – context loads (Testcontainers).
- **Docker**: multi-stage `Dockerfile` (JDK 21 build → JRE 21 Alpine runtime, non-root user).
  Compose runs `postgres` + `api` with healthchecks; API waits for a healthy DB.
- **Flyway**: schema owned by migrations; Hibernate runs with `ddl-auto=validate`.
  The pre-existing local DB was baselined at V1 (`flyway_schema_history`).

## 5. Architecture

```
Client (Postman / Angular)
  → ProjectController         (HTTP only, no business logic)
  → ProjectService(Impl)      (validation rules, mapping, throws domain exceptions)
  → ProjectRepository         (Spring Data JPA)
  → PostgreSQL                (schema from Flyway migrations)

Exceptions → GlobalExceptionHandler → ErrorResponse JSON
```

## 6. How to run

```bash
# Database only (from backend/portfolio-api/infrastructure)
docker compose --env-file ../.env up -d postgres

# App from IntelliJ: run PortfolioApiApplication with env var DB_PASSWORD set

# Whole stack in Docker (API on 8080; use API_PORT=8081 if 8080 is busy)
docker compose --env-file ../.env up -d --build

# Tests (from backend/portfolio-api, Docker must be running)
./mvnw test
```

Health check: `GET http://localhost:8080/actuator/health`.

## 7. Development rules

- Java 21; keep existing Spring Boot / dependency versions unless there is a demonstrated reason.
- Controller → Service → Repository, constructor injection.
- Never expose JPA entities through REST; use request/response DTOs.
- Bean Validation + centralized exception handling; reuse `ErrorResponse`, `PagedResponse`,
  `ResourceNotFoundException`, `InvalidRequestException` for new modules.
- **Every schema change is a new Flyway migration** (`V2__...sql`, `V3__...sql`). Never edit an
  applied migration; never switch `ddl-auto` back to `update`.
- Add unit + integration tests for each new API; keep all tests green.
- Keep credentials out of Git (`.env` is ignored); maintain Docker compatibility.
- Don't break existing APIs. Provide `.http`/Postman requests for each new endpoint.
- Work one phase at a time; confirm before starting the next major task.

## 8. Roadmap

- **Phase 2 – Skills API**: `Skill` (id, name, category, proficiency, yearsOfExperience, createdAt);
  categories Backend, Frontend, Database, Cloud, DevOps, Tools; CRUD under `/api/skills`; migration `V2`.
- **Phase 3 – Experience API**: companyName, jobTitle, employmentType, location, startDate, endDate,
  currentlyWorking, description, technologies; date validation; `/api/experience`.
- **Phase 4 – Education API**: institution, degree, specialization, dates, grade, description.
- **Phase 5 – Certifications API**: name, issuingOrganization, issueDate, expiryDate, credentialId, credentialUrl.
- **Phase 6 – Contact API**: `POST /api/contact`; name, email, subject, message, createdDate, status;
  spam protection / rate limiting; email notifications later.
- **Phase 7 – Security**: Spring Security + JWT, BCrypt, roles ADMIN / PUBLIC; public read, admin write.
- **Phase 8 – Angular frontend**: public pages + admin screens.
- **Phase 9 – Deployment prep**: frontend Dockerfile, full Compose, production profile.
- **Phase 10 – AWS & CI/CD**: EC2/RDS/S3/CloudWatch, GitHub Actions, HTTPS + domain.

## 9. Known notes

- Developer machine has several JDKs; the default `java` is 26. Use **JDK 21**
  (`/Library/Java/JavaVirtualMachines/jdk-21.jdk`) in IntelliJ and `JAVA_HOME`.
- Tests skip inside the Docker build (they need Docker for Testcontainers); run them with `./mvnw test`.
- `@CrossOrigin("http://localhost:4200")` is on `ProjectController`; move to a global CORS config
  in `config/` when more controllers exist.
