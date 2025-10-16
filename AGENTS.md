# Repository Guidelines

## Project Structure & Module Organization
Domain code lives in `src/main/java/com/blog/api`, grouped by feature so controllers, services, and repositories sit together. Shared configuration and security helpers are anchored under `src/main/java/com/blog/api/config`. REST resources load templates and static assets from `src/main/resources/templates` and `src/main/resources/static`. Database migrations belong in `src/main/resources/db/migration`, while supporting manuals sit in `docs/`.

## Build, Test, and Development Commands
- `./gradlew bootRun` — start the Spring Boot API with the `dev` profile and hot reload via DevTools.
- `./gradlew build` — compile, run tests, and assemble the runnable JAR in `build/libs/`.
- `./gradlew flywayValidate` — verify Flyway migrations before applying schema changes.
Run commands from the repository root to ensure the Gradle wrapper resolves the correct Java 17 toolchain.

## Coding Style & Naming Conventions
Default to 4-space indentation and bracket placement consistent with the Spring Boot samples already in the repo. Prefer Lombok annotations (`@Getter`, `@RequiredArgsConstructor`) over handwritten boilerplate. Class names follow PascalCase, REST controllers end with `Controller`, DTOs with `Request` or `Response`, and JPA entities with singular nouns. Method names should read as verbs and mirror HTTP semantics (e.g., `publishFeaturedPost`). Format via `./gradlew spotlessApply` when available; otherwise rely on your IDE’s Google-style formatter.

## Testing Guidelines
Tests reside in `src/test/java/com/...` and use JUnit 5 with Spring test slices. Name test classes after the subject under test (`PostServiceTest`) and methods with `should...` phrasing for clarity. Execute `./gradlew test` locally before pushing; aim to cover new endpoints and security rules with both unit and integration tests. Complex authentication flows should be mirrored with the mocks outlined in `docs/authentication-testing.md`.

## Commit & Pull Request Guidelines
Recent history favors Conventional Commit prefixes (`feat`, `fix`, `chore`) and, when relevant, sprint tags (e.g., `✅ [Sprint 4][Story 1] ...`). Keep subject lines under 72 characters and write imperative descriptions. For pull requests, link the tracking ticket, describe behavioral changes, and attach screenshots or curl samples for new endpoints. Highlight breaking schema updates and include Flyway migration IDs so reviewers can trace linked SQL.

## Environment & Configuration Notes
The app boots with `application.yml`, defaulting to the `dev` profile. Override secrets via environment variables such as `SPRING_MAIL_PASSWORD`, `APP_JWT_SECRET`, and `APP_UPLOAD_DIR`. Log output streams to `logs/application.log`; prune or rotate locally to avoid bloating the workspace. Before deploying or sharing branches, confirm Flyway migrations run cleanly against a MySQL 8 instance that mirrors production settings.
