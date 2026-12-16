# 0001. Use a single repository for API, front end and deployment

- Status: accepted
- Date: 2026-12-16

## Context

TriLog has three parts: a Spring Boot API, an Angular front end, and deployment configuration (Docker Compose, Kubernetes, monitoring). One developer maintains all three, and the project also serves as a portfolio that reviewers should be able to explore easily.

## Options considered

1. **Monorepo** (`api/`, `web/`, `deploy/`, `docs/` in one repository)
   - ➕ A feature that touches the API contract and the UI ships in one pull request.
   - ➕ There is one place to clone, one README and one issue tracker.
   - ➕ Deployment config is versioned together with the code it deploys.
   - ➖ CI must filter by path so it doesn't rebuild everything on every change.
   - ➖ Each component's history is mixed into one shared log.
2. **Polyrepo** (one repository per component)
   - ➕ Each component has independent versioning and access control.
   - ➕ CI pipelines are simple.
   - ➖ Cross-cutting changes need coordinated pull requests.
   - ➖ Release coordination adds overhead that a solo project doesn't need.

## Decision

We chose the **monorepo**. With a single maintainer and a tightly coupled API and UI, the overhead of a polyrepo setup buys nothing. A monorepo is also easier for a reviewer to read.

## Consequences

- GitHub Actions workflows will use `paths:` filters, so API jobs run only when `api/**` changes, and the same for `web/**`.
- Tooling that must work across languages, such as git hooks, should be language-agnostic (see [ADR 0002](0002-git-hooks-lefthook.md)).
