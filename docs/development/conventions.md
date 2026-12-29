# Development Conventions

- Use Java 21 and Spring Boot conventions.
- Organize code by functional module first and layer within the module. The implemented identity/authentication feature uses `code.arena.auth` with `api`, `application`, `domain`, `infrastructure`, `persistence`, and `security` packages.
- Keep the persistent account model in the separate `code.arena.account` feature; authentication depends on it instead of owning it.
- Keep shared concerns that are not feature-owned, such as shared exception handling, under `code.arena.shared`.
- Keep business logic out of controllers and persistence annotations out of public domain contracts.
- Use Lombok `@Getter` and `@Setter` for mutable domain-model accessors rather than hand-writing boilerplate. Prefer getters only for credential-bearing or invariant-protected models; do not generate setters that bypass domain rules.
- Use constructor injection.
- Validate external input at module boundaries.
- Add tests for behavior, state transitions, and authorization.
- Update corresponding documentation with implementation changes.
