# 0005. Use Spring Boot 4.2 instead of Spring Boot 3

- Status: accepted
- Date: 2026-12-23

## Context

The initial project brief specified Spring Boot 3. When the project started (December 2026), the support status was:

| Line | Open-source support ends |
|---|---|
| 3.5 (last 3.x) | 2026-06-30, already ended |
| 4.0 | 2026-12-31 |
| 4.2 | 2027-12-31 |

Source: endoflife.date, checked 2026-12-23.

## Options considered

1. **Spring Boot 3.5.x**
   - ➕ Most existing production codebases still run 3.x, and there are plenty of tutorials and answers online.
   - ➖ A brand-new project would start on a line that no longer gets free security fixes.
2. **Spring Boot 4.2.x**
   - ➕ It has open-source support until the end of 2027.
   - ➕ It brings Spring Framework 7, Jackson 3, JSpecify null-safety annotations and modular starters.
   - ➕ springdoc-openapi 3.x officially supports Boot 4.
   - ➖ There are fewer learning resources, and some Boot 3 tutorials need adapting (starter names, Jackson 3 packages).

## Decision

We chose **Spring Boot 4.2**. The core concepts (dependency injection, Spring MVC, JPA, Security, Actuator) are the same as in 3.x, so the skills transfer both ways. Starting on a supported line is the responsible default.

## Consequences

- Boot 4 uses modular starters: `spring-boot-starter-webmvc` instead of `-web`, and one test starter per starter (`spring-boot-starter-webmvc-test`, …).
- Third-party libraries must be on Boot-4-compatible versions (for example springdoc 3.x).
- We plan to upgrade to each new 4.x minor release while it is supported.
