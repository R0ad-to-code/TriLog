# 0008. Block leaked secrets with GitHub Push Protection

- Status: accepted
- Date: 2026-12-25

## Context

The repository is public, and secrets must never reach it, not even dev defaults. The first line of defence already exists: credentials live in a git-ignored `.env`, and only `.env.example`, with empty values, is committed. We want a second, automated barrier for the case where a secret ends up in a tracked file anyway.

## Options considered

1. **Gitleaks** (local pre-commit hook plus a CI job)
   - ➕ It catches the secret before the commit even exists, so no history rewrite is needed.
   - ➕ Its rules can be extended with custom patterns.
   - ➖ It is one more tool to install for every contributor, and local hooks can be bypassed with `--no-verify`.
   - ➖ It produces false positives that need an allowlist.
2. **GitHub Push Protection** (secret scanning on the server)
   - ➕ There is nothing to install. GitHub rejects the `git push` itself, so `--no-verify` cannot bypass it.
   - ➕ It is free on public repositories, and its provider patterns (GitHub, AWS, Stripe tokens…) have few false positives.
   - ➖ It runs at push time: the secret is already in a local commit, which has to be amended or rebased away.
   - ➖ It only detects **known token formats**. A generic password such as `DB_PASSWORD=hunter2` is not flagged.

## Decision

We chose **GitHub Push Protection**, enabled in the repository settings.

## Consequences

- A push containing a recognised token is rejected. The fix is to remove the secret from the commit (`git commit --amend` or an interactive rebase), **and to rotate it**, since it has left the machine's memory.
- Generic passwords are not covered. Keeping them in the git-ignored `.env` remains the main protection, and code review is the backup.
- The setting lives on GitHub, not in the repository: it must be re-checked if the repository is forked or moved, for example to GitLab, which has its own secret push protection.
- Gitleaks can be added later, in a pre-commit hook or in CI, if custom patterns become necessary.
