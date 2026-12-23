#!/usr/bin/env sh
# Validates a commit message header against Conventional Commits 1.0.0.
# Called by lefthook (commit-msg hook) with the path to the message file.
# Usage: scripts/check-commit-msg.sh <path-to-commit-msg-file>
set -eu

msg_file="$1"
header=$(head -n 1 "$msg_file")

# Let git-generated messages through (merge commits, reverts, autosquash).
case "$header" in
  "Merge "* | "Revert "* | "fixup! "* | "squash! "*) exit 0 ;;
esac

types='feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert'
# <type>(<optional-scope>)<optional !>: <subject>
pattern="^($types)(\([a-z0-9-]+\))?!?: [^ ].*$"

if ! printf '%s\n' "$header" | grep -Eq "$pattern"; then
  echo "✖ Commit message does not follow Conventional Commits:" >&2
  echo "    $header" >&2
  echo "  Expected: <type>(<scope>): <subject>   e.g. feat(api): add session endpoint" >&2
  echo "  Allowed types: $types" >&2
  exit 1
fi

if [ "${#header}" -gt 72 ]; then
  echo "✖ Commit header is ${#header} characters long (max 72)." >&2
  exit 1
fi
