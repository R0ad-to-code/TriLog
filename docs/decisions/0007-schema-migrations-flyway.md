# 0007. Manage the database schema with Flyway, and have Hibernate validate it

- Status: accepted
- Date: 2026-12-23

## Context

The schema will evolve with every milestone: sessions first, then users and ownership, then statistics indexes. It must be identical in local development, CI (Testcontainers), Docker Compose and Kubernetes, and changes must never lose data.

## Options considered

1. **Flyway**: versioned SQL files (`V1__…sql`, `V2__…sql`) applied in order at startup and recorded in `flyway_schema_history`.
   - ➕ The schema is explicit SQL, reviewed in pull requests, and reproducible in every environment.
   - ➕ It supports evolution with data (rename, backfill, constraints) and gives a full history of how the schema changed.
   - ➖ The SQL is written by hand, and the JPA entities must stay aligned with it.
2. **Hibernate `ddl-auto=update`**: Hibernate derives the schema from the entities at startup.
   - ➕ There is no SQL to write, which makes it fast for prototyping.
   - ➖ It never drops or renames safely (a renamed field becomes a new empty column), changes are invisible in review, and it is unsafe in production.

## Decision

We chose **Flyway**, with **`spring.jpa.hibernate.ddl-auto=validate`**. Flyway owns the schema, and Hibernate only checks at startup that the entities match it, refusing to start on any mismatch.

## Consequences

- Every schema change is a new `V<n>__<description>.sql` file in `api/src/main/resources/db/migration`. An applied migration is never edited, because Flyway checksums would fail. To fix one, write a new migration.
- Business rules are enforced twice, by Bean Validation in the API and by `CHECK` constraints in the database (defence in depth).
- Integration tests run the real migrations against a real PostgreSQL (Testcontainers), so a broken migration fails CI.
