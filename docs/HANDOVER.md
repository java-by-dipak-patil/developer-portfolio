# Developer Portfolio – Project Handover

Context document for continuing development (with Claude or anyone else).
Last updated: 2026-12-25 — backend and frontend complete (public site, admin area, tests, CI, production Docker setup). Next: AWS deployment.

## 1. Project overview

A full-stack developer portfolio showcasing profile, skills, experience, projects, education,
certifications and contact information. Goal: a production-quality application that demonstrates
backend engineering, REST API design, database design, Docker, frontend development and cloud
deployment, suitable for technical interviews and public deployment.

## 2. Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21, **Spring Boot 4.2.1**, Spring Web MVC, Spring Data JPA, Hibernate, Bean Validation, **Spring Security 7 (JWT resource server)**, Maven |
| Database | PostgreSQL 17 (`portfolio_db`, user `portfolio_user`), **Flyway** migrations |
| Testing | JUnit 5, Mockito, AssertJ, MockMvc, **Testcontainers** (PostgreSQL 17) |
| DevOps | Docker Desktop, multi-stage Dockerfile, Docker Compose, Git/GitHub, **GitHub Actions CI** |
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
│   │   ├── controller/   Project, Skill, Experience, Education, Certification, Contact, Auth controllers
│   │   ├── service/      *Service interfaces (+ impl/), AuthService, ContactService
│   │   ├── repository/   one Spring Data repository per entity, AppUserRepository
│   │   ├── entity/       Auditable (createdAt/updatedAt base), Project, Skill, Experience, Education,
│   │   │                 Certification, ContactMessage, AppUser + enums (SkillCategory, EmploymentType,
│   │   │                 ContactStatus, Role), Profile (singleton)
│   │   ├── dto/          *Mapper classes; request/ and response/ records (PagedResponse, ErrorResponse, TokenResponse)
│   │   ├── exception/    GlobalExceptionHandler, ResourceNotFound, InvalidRequest, DuplicateResource,
│   │   │                 RateLimitExceeded exceptions
│   │   ├── validation/   DateRange + @ValidDateRange (cross-field date rules)
│   │   ├── security/     JwtTokenService, JsonSecurityErrorHandler, AppUserDetailsService, AdminUserInitializer
│   │   ├── util/         PageRequestFactory (pagination rules), RateLimiter (sliding window)
│   │   └── config/       SecurityConfig, WebConfig (CORS), RateLimitConfig
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── db/migration/ V1 projects … V8 profile (Flyway)
│   ├── src/test/         unit, @WebMvcTest, Testcontainers integration + security tests;
│   │                     resources/config/application.properties = test-only secrets
│   ├── infrastructure/docker-compose.yml
│   ├── postman/portfolio-api.postman_collection.json
│   ├── portfolio-api.http + http-client.env.json (IntelliJ HTTP client)
│   ├── Dockerfile, .dockerignore, .env.example
│   └── .env              secrets — git-ignored, never commit
├── .github/workflows/backend-ci.yml
├── frontend/             (planned)
└── docs/HANDOVER.md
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

### Phase 2 – Skills API ✅

- CRUD under `/api/skills`; `GET` supports `?category=BACKEND` plus pagination
  (defaults: `size=20`, `sortBy=name`, `direction=asc`; sortable: id, name, category, proficiency,
  yearsOfExperience, createdAt).
- `Skill`: name (≤100, required), category (`SkillCategory` enum: BACKEND, FRONTEND, DATABASE, CLOUD,
  DEVOPS, TOOLS), proficiency (**1–5**, required), yearsOfExperience (0–50, optional).
- Names are trimmed and **unique case-insensitively**: service check → `DuplicateResourceException` (409),
  backed by a `UNIQUE INDEX ON skills (LOWER(name))` in V2. DB CHECK constraints mirror the validation.
- Invalid enum values return 400 listing the allowed values.
- Shared code extracted: `Auditable` (timestamps), `PageRequestFactory` (pagination rules),
  `WebConfig` (global CORS from `app.cors.allowed-origins`, replaces `@CrossOrigin`).
- Tests: 50 total (22 new: `SkillServiceImplTest`, `SkillControllerTest`, `SkillControllerIntegrationTest`).

### CI – GitHub Actions ✅

`.github/workflows/backend-ci.yml` runs on PRs into `main` and pushes to `main` touching `backend/**`:
1. **Build & test** – JDK 21, Maven cache, `./mvnw -B verify` (Testcontainers works on GitHub runners).
2. **Docker image builds** – runs only if tests pass (`needs: test`); Buildx with GHA layer cache, no push.

Lessons already learned the hard way: CI caught a Linux-only timestamp precision bug (now handled in
`Auditable`), and the Docker build uses `maven:3.10.2-eclipse-temurin-21` instead of downloading Maven
via `mvnw` inside the build.

### Phase 3 – Experience API ✅
`/api/experience` CRUD, newest first by default. Fields: companyName, jobTitle, employmentType
(FULL_TIME, PART_TIME, CONTRACT, FREELANCE, INTERNSHIP), location, startDate, endDate, currentlyWorking,
description, technologies. Date rules via `@ValidDateRange`: no future dates, end ≥ start,
current job ⇔ no end date (also enforced by V3 CHECK constraints).

### Phase 4 – Education API ✅
`/api/education` CRUD, newest first. institution, degree, specialization, startDate, endDate,
currentlyStudying, grade (free text), description. Same date rules as Experience.

### Phase 5 – Certifications API ✅
`/api/certifications` CRUD, newest first. certificationName, issuingOrganization, issueDate, expiryDate
(optional, may be in the future, ≥ issueDate), credentialId, credentialUrl (validated URL).
Response includes a computed `expired` flag.

### Phase 6 – Contact API ✅
- Public `POST /api/contact` → 202 with a generic thank-you (no id or data echoed).
- Spam protection: honeypot field `website` (filled → silently dropped) and a rate limit of
  5 submissions / hour / client IP → 429 with `Retry-After`.
- Admin inbox: `GET /api/contact?status=NEW`, `GET /api/contact/{id}`, `PATCH /api/contact/{id}/status`
  (NEW / READ / ARCHIVED), `DELETE /api/contact/{id}`.
- Email notifications: not implemented (later integration).

### Phase 7 – Authentication & Authorization ✅
- `POST /api/auth/login` → `{ accessToken, tokenType: "Bearer", expiresIn: 3600 }` (HS256 JWT,
  claims: iss, sub, iat, exp, roles). Login rate-limited to 10 attempts / 15 min / IP.
- Public: all GETs on projects/skills/experience/education/certifications, `POST /api/contact`,
  login, `/actuator/health`. **ADMIN**: every create/update/delete and the contact inbox.
- 401 (no/invalid/expired token) and 403 (no ADMIN role) use the standard `ErrorResponse` shape.
- Accounts in `users` table (V7), BCrypt hashes. The admin is created at startup from
  `ADMIN_USERNAME` / `ADMIN_PASSWORD` (12+ chars) if missing; changing the env vars later does not
  change an existing account.
- App refuses to start without a `JWT_SECRET` of ≥ 32 bytes.

### Phase 8 prep – Profile API ✅
Singleton profile for the Home/About page: `GET /api/profile` (public; 404 "Profile has not been set up
yet" until saved) and `PUT /api/profile` (ADMIN; creates the first time, replaces afterwards). Fields:
fullName, headline, bio, location, email, photoUrl, resumeUrl, githubUrl, linkedinUrl, websiteUrl.
V8 migration; `CHECK (id = 1)` guarantees a single row. In Postman, *Save my profile* only sends when
`allowProfileSave=true`, so collection runs never overwrite the real profile.

### Phase 8 – Angular frontend ✅
`frontend/portfolio-web`: Angular 22 + Angular Material, signals, `httpResource`, Signal Forms, Vitest.
- **Public site (8a):** Home (hero, stats, featured projects), Skills, Experience, Projects, Education,
  Certifications, Contact; light/dark theme; dev proxy `/api` → `:8080`.
- **Admin area (8b), `/admin`:** login (JWT in sessionStorage, auto-logout at expiry), auth interceptor
  (token only on admin requests — mirrors SecurityConfig), route guard; dashboard, profile editor, CRUD
  dialogs for every section, contact inbox. Lazy-loaded. Footer has an Admin link.
- **Tests:** 73 Vitest unit tests (auth, interceptor rules, guard, form rules, API error mapping, components).
- **Data:** `backend/portfolio-api/postman/my-portfolio-data.postman_collection.json` loads the resume
  content (email via the `profileEmail` variable, never committed).

### Phase 9 – Production Docker setup ✅
`backend/portfolio-api/infrastructure/docker-compose.yml` runs the full stack:
`web` (Nginx, the only public service) → `api` (Spring Boot) → `postgres`.
- `frontend/portfolio-web/Dockerfile` + `nginx.conf`: serves the Angular build (SPA fallback, gzip,
  immutable caching of hashed bundles, no-cache index.html, security headers), proxies `/api/` and
  `/actuator/health` to the API.
- Nginx replaces `X-Forwarded-For` with the real client IP and Spring uses
  `server.forward-headers-strategy=native`, so per-IP rate limits work behind the proxy and can't be
  bypassed by spoofing the header (verified: 11th login attempt with fake IPs still gets 429).
- Run: `docker compose --env-file ../.env up -d --build` from `backend/portfolio-api/infrastructure`
  (`WEB_PORT` default 80, `API_PORT` default 8080 bound to 127.0.0.1).

### Verification
- 99 automated tests (`./mvnw test`, Docker required).
- Postman collection: 65 requests / 146 assertions, verified with Newman against a fresh Docker stack.

### Phase 10 – Deploy kit ✅ (deployment itself pending)
Decisions: one EC2 server (Ubuntu 24.04, t4g.small, 2 GB), PostgreSQL in a container (with daily backups),
own domain, Caddy for automatic HTTPS.
- `deploy/docker-compose.prod.yml`: caddy (80/443, Let's Encrypt) → web → api → postgres; memory limits,
  health checks, `restart: unless-stopped`, only Caddy exposed.
- `deploy/Caddyfile` (HSTS, www → apex redirect), `deploy/.env.example`, `deploy/deploy.sh` (pull + rebuild),
  `deploy/backup.sh` (daily `pg_dump`, 14 days retention).
- `deploy/README.md`: step-by-step AWS guide (account security, EC2, Elastic IP, DNS, Docker install, secrets,
  data migration from the laptop, backups, updates, troubleshooting).
- Verified locally with `DOMAIN=localhost`: HTTP→HTTPS redirect, HTTP/2, HSTS, www redirect, API and admin
  through both proxies, spoofed `X-Forwarded-For` still rate-limited, backup → data loss → restore.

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

# App from IntelliJ: run PortfolioApiApplication with env vars
#   DB_PASSWORD, JWT_SECRET, ADMIN_USERNAME, ADMIN_PASSWORD  (see .env.example)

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

- Backend follow-ups (optional): email notification for new contact messages, refresh tokens,
  admin password change endpoint, profile/"About me" API for the Home page.
- **Phase 10 – AWS deployment** (in progress): deploy kit ready in `deploy/` (see below); next is creating
  the AWS account, domain and EC2 server, then optional automatic deploys from GitHub Actions.

## 9. Known notes

- Developer machine has several JDKs; the default `java` is 26. Use **JDK 21**
  (`/Library/Java/JavaVirtualMachines/jdk-21.jdk`) in IntelliJ and `JAVA_HOME`.
- Tests skip inside the Docker build (they need Docker for Testcontainers); run them with `./mvnw test`.
- New entities should extend `Auditable` and list endpoints should use `PageRequestFactory`.
- Spring Boot DevTools restarts a running IntelliJ app when `target/classes` changes, which also runs
  any new Flyway migration against the local DB.
- Optional: add a branch ruleset on `main` requiring the two CI checks before merging.
- Jackson 3 (Boot 4) rejects missing values for primitive fields: use `Boolean`/`Integer` in request
  records and default them in the compact constructor (see `ExperienceRequest`).
- Rate limits are in-memory per instance; behind a reverse proxy set `server.forward-headers-strategy`
  so `getRemoteAddr()` is the real client IP.
