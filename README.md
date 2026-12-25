# TriLog

[![api](https://github.com/R0ad-to-code/TriLog/actions/workflows/api.yml/badge.svg)](https://github.com/R0ad-to-code/TriLog/actions/workflows/api.yml)

A triathlon training log: record swim, bike and run sessions, and track weekly volume, 12-week progression and personal records.

> 🚧 Work in progress. This is a portfolio project to practise full-stack and DevOps skills: Spring Boot, Angular, Docker, Kubernetes, Prometheus/Grafana and GitHub Actions.

## Repository layout

| Path | Content | Status |
|---|---|---|
| `api/` | Spring Boot 4 REST API (Java 21, Maven) | 🚧 in progress |
| `web/` | Angular front end | planned |
| `deploy/` | Docker Compose, Kubernetes manifests, monitoring config | planned |
| `docs/decisions/` | Architecture Decision Records (ADRs) | ✅ |

## Prerequisites (local development)

| Tool | Version | Why |
|---|---|---|
| JDK | 21 ([Eclipse Temurin](https://adoptium.net)), e.g. `brew install --cask temurin@21` | Runs the API |
| Node.js | 26 LTS, via [nvm](https://github.com/nvm-sh/nvm) (`.nvmrc`) | Builds the front end |
| Docker | Any recent engine (OrbStack or Docker Desktop) | PostgreSQL, Testcontainers, full stack |
| [Lefthook](https://lefthook.dev) | 2.x | Git hooks (`npm install -g lefthook`) |

After cloning, run this once:

```sh
lefthook install   # activates the git hooks defined in lefthook.yml
```

## Running locally

```sh
cp .env.example .env          # then set DB_PASSWORD (never commit .env)
docker compose up -d --wait   # PostgreSQL 18 on localhost:5433
cd api && ./mvnw spring-boot:run
curl localhost:8080/actuator/health   # {"status":"UP",...}
```

Flyway applies the migrations in `api/src/main/resources/db/migration` at startup.

## Tests

```sh
cd api && ./mvnw verify   # unit and integration tests, plus the formatting check (Spotless)
```

Integration tests start a throwaway PostgreSQL with [Testcontainers](https://testcontainers.com). They need a running Docker engine, but no `.env`.

GitHub Actions runs the same `./mvnw verify` on every pull request and push to `main` that touches `api/` (see [`.github/workflows/api.yml`](.github/workflows/api.yml)).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for the commit conventions and the branch and pull request workflow.
