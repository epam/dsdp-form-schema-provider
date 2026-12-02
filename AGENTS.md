# AGENTS.md — form-schema-provider

> Global code style, Javadoc rules, environment config policy, Git conventions,
> and prohibited operations are defined in the [Global CLAUDE.md](../CLAUDE.md).
> This file covers only what is specific to this service.

---

## Build & Test Commands

```shell
# Full build: compile + tests + integration tests + checkstyle + SBOM generation
mvn verify

# Build without tests
mvn package -DskipTests

# Unit tests only
mvn test

# Integration tests only
mvn verify -DskipUnitTests

# Run a single test class
mvn test -Dtest=FormControllerTest
mvn test -Dtest=FormSchemaProviderServiceTest
mvn test -Dtest=FormSchemaValidationServiceTest

# Run a single test method
mvn test -Dtest=FormControllerTest#shouldGetForm

# Checkstyle only
mvn checkstyle:check

# Skip checkstyle during build
mvn verify -Dcheckstyle.skip
```

Tests are split into two categories:
- **Unit tests** (`src/test/java/`) — named `*Test.java`, use JUnit 5 + AssertJ + embedded MongoDB (Flapdoodle)
- **Integration tests** (`src/it/java/`) — named `*IT.java`, run via `maven-failsafe-plugin` with Spring Boot context

Both use embedded MongoDB via `spring-boot-starter-data-mongodb` for isolation.

---

## Architecture

This is a **single-module Spring Boot service** that provides APIs for storing and retrieving form schemas
using Redis storage and MongoDB for data persistence.

**Main Components:**

| Component | Purpose |
|---|---|
| `FormController` | REST API endpoints for form schema operations (`/forms`) |
| `CardsController` | REST API endpoints for card operations (`/cards`) |
| `FormSchemaProviderService` | Business logic for form schema management |
| `FormSchemaValidationService` | JSON schema validation using `json-schema-validator` |
| `CardsService` | Business logic for card operations |
| `FormRepository` | MongoDB data access layer using Spring Data MongoDB |
| `FormSchema` | Entity model representing form schema in MongoDB |

**Key Technologies:**
- **Data Storage:** MongoDB (via `spring-boot-starter-data-mongodb`)
- **Validation:** `json-schema-validator` (networknt library)
- **Security:** `ddm-starter-security` — authentication headers passed via `@RequestHeader HttpHeaders`
- **Error Handling:** `ddm-starter-error-handler` — structured exception handling
- **Logging:** `ddm-starter-logger` — observability and tracing
- **OpenAPI:** `springdoc-openapi-starter-webmvc-ui` — API documentation

---

## Security Configuration

This service is a **Spring Boot REST API** — it has no client-side security layer of its own. Authentication
headers (JWT tokens, X-Access-Token, etc.) are passed by the client via `@RequestHeader HttpHeaders`
parameters on controller methods. The `ddm-starter-security` starter provides utility support for
handling these headers. No Spring Security starter is included.

---

## Testing Conventions

- **Location:** `src/test/java/` and `src/it/java/`
- **Unit test naming:** `*Test.java` (JUnit 5 + AssertJ + embedded MongoDB via Flapdoodle)
- **Integration test naming:** `*IT.java` (run via `maven-failsafe-plugin` with Spring Boot context)
- **Frameworks:** JUnit 5 + AssertJ + embedded MongoDB for isolation
- **Base class:** Integration tests extend `BaseIT`, which sets up MongoDB and Spring Test context
- **Sonar coverage exclusion:** `**/config/**`, `**/dto/**`, `**/entity/**`, `**/util/Header*` packages are excluded from coverage checks.

---

## Code Style

### Formatting
- Java 21, 2-space indentation, max line length 120 characters.
- `var` and `final var` are used for local variable type inference throughout.
- Follow Google Java Style Guide.

### Imports
- **Never** use fully-qualified class names inline (e.g., write `List`, not `java.util.List`).
- Static imports at the top (e.g., WireMock DSL: `import static com.github.tomakehurst.wiremock.client.WireMock.*`).
- No wildcard imports.
- Import order: static → `java.*` → third-party → Spring → internal DDM packages.

### Lombok
Use the standard quartet on DTOs:
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
```
For DTOs that extend another DTO, use:
```java
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
```
For DTOs requiring Jackson deserialization with a builder (no public no-arg constructor):
```java
@Data
@Builder
@Jacksonized
```
For immutable value objects, use selective `@Getter` per field + `@Builder` (see `ByteArrayMultipartFile`).
Use `@Builder.Default` to specify default field values.

### Naming
- Classes: `PascalCase`
- Methods / variables: `camelCase`
- Constants: `UPPER_SNAKE_CASE`
- Test methods: `should*` pattern (e.g., `shouldSendDeleteRequest`, `shouldHandleValidationException`)
- Feign bean names: kebab-case strings (e.g., `"digital-document-internal-api-v2-client"`)

### Javadoc
- **Always** use `/** */` for class-level and public method documentation.
- Use `//` only for short clarifications *inside* method bodies.
- Feign interface methods with non-trivial parameters must have `@param`, `@return`, `@throws`.
- DTO fields with domain meaning (non-obvious semantics) should have field-level Javadoc.
- Validation annotations must carry human-readable `message` attributes:
  `@NotBlank(message = "System ID is required")`.

### Error Handling
- Throw `IllegalStateException` (with cause) when an unrecoverable internal error occurs
  (e.g., failing to decode an error response body): `throw new IllegalStateException("...", e)`.
- Do **not** swallow exceptions silently.
- Feign error decoding: check status code explicitly, deserialize with `JsonMapper`, and
  wrap checked `IOException` in `IllegalStateException`.

### Dependency Injection
- **No field injection** (`@Autowired` on fields) in production code.
- Use constructor injection (Lombok `@RequiredArgsConstructor` where applicable).
- `@Autowired` is acceptable in `@SpringBootTest` test classes only.

### Environment Configuration
- **Never** hardcode URLs or environment-specific values in Java or `application.yaml`.
- Use `${PROPERTY_NAME}` with **no default** (e.g., `url = "${digital-document-service.url}"`).
- Hardcoded localhost values are acceptable **only** in `src/test/resources/application.yml`.

### Feign Client Patterns
- Register clients explicitly with `@EnableFeignClients(clients = {MyClient.class})` — no classpath scan.
- One `@Configuration` class per logical group of clients.
- `@Bean` return types should be interface types (e.g., `ErrorDecoder`), not implementation types.
- Pass headers explicitly via `@RequestHeader HttpHeaders headers` parameters.
