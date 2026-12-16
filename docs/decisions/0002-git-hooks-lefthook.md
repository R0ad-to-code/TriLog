# 0002. Manage git hooks with Lefthook

- Status: accepted
- Date: 2026-12-16

## Context

We want the commit-message convention and the formatters and linters to run automatically before code leaves the developer's machine. The repository mixes Java (Maven) and TypeScript (npm), and has no root `package.json` (see [ADR 0001](0001-monorepo.md)).

## Options considered

1. **Lefthook**: a standalone Go binary configured by `lefthook.yml`.
   - ➕ It is language-agnostic, so it can call Maven, npm or a shell script equally well.
   - ➕ It can run hooks in parallel and only on staged files (`{staged_files}`).
   - ➖ Each developer must install the binary once, with `npm i -g lefthook` or a release download.
2. **Husky**: a Node package that wires hooks through `package.json`.
   - ➕ It is very common in JavaScript projects and familiar to many front-end developers.
   - ➖ It needs a `package.json` at the repository root, which would only exist for Husky in a Java and Angular monorepo.
   - ➖ Its hooks are plain shell scripts, so there is no built-in parallelism or staged-file filtering (that usually requires adding lint-staged).

## Decision

We chose **Lefthook** because it fits a polyglot monorepo without adding a root Node project just for tooling.

## Consequences

- `lefthook install` must be run once after cloning (documented in the README).
- Hooks are a convenience, not a guarantee: anyone can bypass them with `git commit --no-verify`. The CI pipeline therefore re-runs the same checks and is the real gate.
