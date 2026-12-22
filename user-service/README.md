# User Service

Spring Boot service for user profiles, roles, permissions, teacher-language assignments, and audit logs.

## Requirements

- Java 17 or later
- Maven 3.6.3 or later
- PostgreSQL

## Configuration

Set these environment variables before running the service:

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | `8081` | HTTP port |
| `DB_URL` | `jdbc:postgresql://localhost:5432/lingua_user` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `lingua_user` | Database user |
| `DB_PASSWORD` | empty | Database password |
| `JWT_ISSUER` | `lingua-auth` | Expected JWT issuer |
| `JWT_SECRET_BASE64` | required | Base64 encoded HS256 key, at least 32 bytes before encoding |

Do not commit production secrets. Flyway runs the versioned migrations on application startup; Hibernate validates the resulting schema.

## Build and run

```powershell
mvn -DskipTests package
mvn spring-boot:run
```

The service listens on port `8081` by default. `GET /api/health` is public.

## OpenAPI

- JSON: `/v3/api-docs`
- YAML: `/v3/api-docs.yaml`
- Swagger UI: `/swagger-ui.html`

The specification is generated from the Spring controllers and DTO schemas. Authenticated operations use the `bearerAuth` HTTP Bearer/JWT scheme.

Export a snapshot after starting the service:

```powershell
Invoke-WebRequest http://localhost:8081/v3/api-docs -OutFile openapi.json
Invoke-WebRequest http://localhost:8081/v3/api-docs.yaml -OutFile openapi.yaml
```

The shared response contracts are `PageResponse<T>` (`items`, `page`, `size`, `totalElements`, `totalPages`) and `ApiErrorResponse` (`timestamp`, `status`, `error`, `code`, `message`, `path`, `traceId`, `fieldErrors`).

## Current API scope

User profile routes, role/permission management, assignments, effective permissions, and paged audit log reads are in this service. Authentication/registration, Course Content, Learning, and dashboard statistics are separate services or future API contracts.
