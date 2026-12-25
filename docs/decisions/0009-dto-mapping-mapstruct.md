# 0009. Map entities to DTOs with MapStruct

- Status: accepted
- Date: 2026-12-25

## Context

The API never exposes JPA entities directly. Request and response bodies are Java `record` DTOs, so the JSON contract and the table can evolve separately, and clients cannot set fields such as `id` or `createdAt`. Something has to copy values between entities and DTOs.

## Options considered

1. **Hand-written mapping methods**
   - ➕ There is no extra dependency or build step, and every line is visible.
   - ➖ The copying code is repetitive. A field added to the entity but forgotten in the mapper stays `null`, and nothing warns about it.
2. **MapStruct** (an annotation processor that generates the mapping code at compile time)
   - ➕ It generates plain Java, with no reflection at runtime. The code is readable in `target/generated-sources/annotations`.
   - ➕ With `unmappedTargetPolicy = ERROR`, a target field that nothing maps **breaks the build**.
   - ➕ It is widely used in Spring codebases.
   - ➖ It adds an annotation processor to configure in `maven-compiler-plugin`, and its errors are sometimes cryptic.

## Decision

We chose **MapStruct 1.6.3**, the latest stable release (1.7 was still a release candidate). Mappers use `componentModel = SPRING`, so they are injected as beans, and `unmappedTargetPolicy = ERROR`.

## Consequences

- `mapstruct-processor` is declared in `annotationProcessorPaths`. Any future annotation processor, such as Hibernate's metamodel generator, must be added to the same list.
- Type conversions are implicit. For example, the request's `Integer perceivedEffort` becomes the entity's `Short` through `.shortValue()`. This is safe only because Bean Validation has already restricted the value to 1–10.
- Unit tests use the real generated mapper (`new TrainingSessionMapperImpl()`) rather than a mock.
