# Contributing

## Workflow

1. Each milestone gets its own branch from `main`, named `<type>/<short-topic>` (for example `feat/sessions-crud` or `chore/bootstrap`).
2. Make small, focused commits.
3. Open one pull request per milestone. Merge it only when CI is green.

## Git hooks

Run `lefthook install` once after cloning. The hooks are defined in `lefthook.yml`:

| Hook | What it does |
|---|---|
| `pre-commit` | When staged files include Java under `api/`, it checks the JDK, runs `spotless:apply`, and re-stages the formatted files |
| `commit-msg` | It rejects messages that do not follow Conventional Commits |

The hooks need JDK 21 visible to git. If a commit fails with `not in the allowed range [21,22)`, your git client (for example a GUI) does not see your shell's `JAVA_HOME`.

## Secrets

Never commit secrets, not even dev defaults. Put them in `.env`, which is git-ignored, and document the keys in `.env.example`. GitHub Push Protection rejects pushes containing known token formats (see [ADR 0008](docs/decisions/0008-secret-scanning-push-protection.md)). It does not catch generic passwords, so the `.env` rule is what really protects you.

## Commit messages: Conventional Commits

We follow [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/). The `commit-msg` git hook enforces it (see `lefthook.yml`).

```
<type>(<optional scope>)!: <subject in imperative mood, max 72 chars>

<optional body: explain WHY, not what>
```

| Type | Use for |
|---|---|
| `feat` | A new user-facing feature |
| `fix` | A bug fix |
| `docs` | Documentation only |
| `style` | Formatting only, with no logic change |
| `refactor` | A code change that neither fixes a bug nor adds a feature |
| `perf` | A performance improvement |
| `test` | New or corrected tests |
| `build` | The build system or dependencies (Maven, npm, Dockerfiles) |
| `ci` | The CI configuration (GitHub Actions) |
| `chore` | Maintenance that doesn't touch src or tests |
| `revert` | Reverts a previous commit |

Scopes in use: `api`, `web`, `deploy`, `ci`, `docs`. A `!` after the type or scope marks a breaking change.

Examples:

```
feat(api): add weekly volume endpoint
fix(web): keep effort slider within 1-10
docs: add ADR for database migrations
```

## Architecture Decision Records

Every significant technical decision is recorded in [`docs/decisions/`](docs/decisions/), using the template [`0000-template.md`](docs/decisions/0000-template.md). ADRs are immutable once accepted. To change a decision, write a new ADR that supersedes the old one.
