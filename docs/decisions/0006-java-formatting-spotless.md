# 0006. Enforce Java formatting with Spotless and palantir-java-format

- Status: accepted
- Date: 2026-12-23

## Context

We want consistent Java formatting with zero debate in code review, enforced both locally and in CI.

## Options considered

1. **Spotless** (Maven plugin) with an opinionated formatter
   - ➕ It auto-fixes with `./mvnw spotless:apply`, and `spotless:check` fails the build on unformatted code.
   - ➕ There is no rule file to maintain.
   - ➖ It only covers formatting, not code smells.
2. **Checkstyle**
   - ➕ It enforces rules beyond formatting (naming, unused imports, method length).
   - ➖ It only reports problems and never fixes them.
   - ➖ Its rule file needs tuning and upkeep.

For the formatter itself, google-java-format uses 2-space indentation and palantir-java-format uses 4. Palantir matches our `.editorconfig`, which sets 4 spaces for Java.

## Decision

We chose **Spotless with palantir-java-format**, plus `removeUnusedImports` and `importOrder`.

## Consequences

- `spotless:check` is bound to `verify`, so `./mvnw verify` fails in CI on unformatted code.
- A Lefthook `pre-commit` hook runs the formatter locally before each commit.
- Code smells and potential bugs are left to static analysis (milestone 9), not to the formatter.
