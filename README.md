# kudget

[![CI](https://github.com/ctrl-kinge/kudget/actions/workflows/ci.yml/badge.svg)](https://github.com/ctrl-kinge/kudget/actions/workflows/ci.yml)

A personal expense-tracker REST API in **Kotlin + Ktor** — the flagship
project of a JVM-learning track. A typed, coroutine-based counterpart to
the Python/Flask work in [KhetiaIS](https://github.com/ctrl-kinge/KhetiaIS)
and the forecasting work in
[sales-forecaster](https://github.com/ctrl-kinge/sales-forecaster).

Built on the all-JetBrains stack: Ktor (server), Exposed (SQL), H2
(dev/test), kotlinx.serialization, JUnit 5 — every wire visible, no
autoconfiguration magic.

## Roadmap

- [x] **Phase 1 — Scaffold:** Gradle/Ktor project, `/health`, CI on JDK 21
- [x] **Phase 2 — Categories:** model → repository → service → routes (+ tests)
- [x] **Phase 3 — Transactions:** same slice + `?month=YYYY-MM` filtering
- [x] **Phase 4 — Summary + validation:** `/summary` aggregation, error handling
- [ ] **Phase 5 — Ship it:** Docker ✅ · Postgres persistence ✅ · deploy ⬜

## Architecture

Three layers with a one-way dependency direction (routes → services →
repository interfaces) plus serializable models:

```
src/main/kotlin/com/kudget/
├── Application.kt      # Ktor module + entry point
├── model/             # data classes (@Serializable)
├── routes/            # HTTP endpoints — parse, validate, delegate
├── service/           # domain logic — unit-testable, no server/DB
└── repository/        # Exposed queries behind Kotlin interfaces
```

## Endpoints (target)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/health` | liveness — `{"status":"ok"}` |
| POST/GET/DELETE | `/categories` | manage income/expense categories |
| POST/GET/DELETE | `/transactions` | record spending (`?month=` filter) |
| GET | `/summary?month=YYYY-MM` | per-category totals + net |

## Running

Requires a JDK (21+). The Gradle wrapper handles Gradle itself.

```bash
./gradlew run      # starts the server on http://localhost:8080
./gradlew test     # runs the test suite
```

```bash
curl localhost:8080/health      # {"status":"ok"}
```

### With Docker

A multi-stage build compiles the app distribution (`installDist`) and
runs it on a JRE-only, non-root image:

```bash
docker compose up --build        # http://localhost:8080
# or
docker build -t kudget . && docker run -p 8080:8080 kudget
```

CI builds this image and smoke-tests `/health` on every push.

`docker compose up` runs the app against **PostgreSQL**: the
`ExposedCategoryRepository` / `ExposedTransactionRepository` take over
when a `DB_URL` is set (see below), while local `./gradlew run` and the
test suite fall back to the in-memory repositories — same interfaces,
chosen at startup.

| Variable | Purpose | Default |
|----------|---------|---------|
| `DB_URL` | JDBC URL; absent → in-memory | *(unset)* |
| `DB_USER` / `DB_PASSWORD` | credentials | empty |
| `DB_DRIVER` | JDBC driver class | `org.postgresql.Driver` |
