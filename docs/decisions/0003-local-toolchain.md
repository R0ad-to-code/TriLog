# 0003. Install JDK and Node locally, use Docker for services only

- Status: accepted
- Date: 2026-12-16

## Context

The development machine is a dual-core Intel MacBook with 8 GB of RAM and less than 20 GB of free disk. We need a JDK, Maven, Node and Angular tooling, plus PostgreSQL and the monitoring stack.

## Options considered

1. **Local toolchain**: JDK 21 (see [ADR 0004](0004-jdk-distribution.md)), Node via nvm, Maven via the Maven Wrapper. Docker runs only services such as PostgreSQL, Testcontainers, Prometheus and Grafana.
   - ➕ The IDE runs and debugs tests natively, and the feedback loop is fast on a slow CPU.
   - ➕ Testcontainers talks to the Docker engine directly, with no Docker-in-Docker.
   - ➕ The disk footprint is smaller (a JDK is about 350 MB, compared with about 1–1.5 GB for Maven and Node build images).
   - ➖ Tools are installed on the host. Each developer must install the right versions.
2. **Containerised toolchain** (Dev Container or `docker run maven:…`)
   - ➕ The environment is identical for every contributor, and nothing is installed on the host.
   - ➖ It uses more disk and more RAM on this machine.
   - ➖ Bind-mounted `node_modules` and `~/.m2` are slow on macOS.
   - ➖ Testcontainers needs the Docker socket mounted into the container.

## Decision

We chose the **local toolchain**. Reproducibility comes from version pins instead of containers: `.nvmrc` pins Node, the Maven Wrapper pins Maven, and the Maven Enforcer plugin fails the build on any JDK other than 21.

## Consequences

- Building inside Docker still happens where it matters, in the multi-stage Dockerfiles used by CI and deployment (milestone 7).
- The version pins must be kept up to date when versions change.
