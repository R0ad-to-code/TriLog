# 0004. Use Eclipse Temurin 21 as the JDK

- Status: accepted
- Date: 2026-12-23

## Context

The API targets Java 21 (LTS). The development machine runs macOS 13 on Intel. We first planned to use SDKMAN to manage JDKs, but SDKMAN requires Bash 4 or later, and macOS ships Bash 3.2. A Homebrew `openjdk@21` (21.0.8) was already installed as a dependency of another tool.

## Options considered

1. **Reuse the existing Homebrew `openjdk@21` (21.0.8)**
   - ➕ It is already installed and needs no extra disk.
   - ➖ It is several security patches behind.
   - ➖ Homebrew ships no prebuilt bottle for macOS 13, so `brew upgrade` would compile the JDK from source unless the formula is pinned.
   - ➖ It is tied to another formula's dependency tree.
2. **Eclipse Temurin 21 via `brew install --cask temurin@21`**
   - ➕ It is the current patch release, installed in `/Library/Java`, so `java_home` and IntelliJ detect it automatically.
   - ➕ It is the same distribution as the `eclipse-temurin` Docker images used for the runtime, so dev and prod run the same JDK build.
   - ➖ It needs about 350 MB of disk and admin rights to install the `.pkg`.

## Decision

We chose **Eclipse Temurin 21**, mainly for dev/prod parity with the `eclipse-temurin` container images and for regular security updates.

## Consequences

- `JAVA_HOME` is set with `/usr/libexec/java_home -v 21` in the shell profile.
- The Maven Enforcer plugin (milestone 1) fails the build on any other JDK version. This replaces the `.sdkmanrc` file we would have had with SDKMAN.
