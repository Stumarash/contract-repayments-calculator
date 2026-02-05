# CLAUDE.md

Guide for AI assistants working on this codebase.

## Project Overview

Contract Repayments Calculator - a Spring Boot web application for calculating device contract repayments. Calculates monthly payments for 12, 24, and 36-month contracts using compound interest (6.5% annual rate). Currency is South African Rand (ZAR). Includes user registration/login with Spring Security.

## Tech Stack

- **Java 21** with **Spring Boot 3.4.1**
- **Maven** build system (use `./mvnw` wrapper)
- **Spring Security 6** (BCrypt, form login, DAO authentication)
- **Spring Data JPA** with **H2** in-memory database
- **Thymeleaf** server-side templates with **Bootstrap 5.3.2**
- **Lombok** for boilerplate reduction (`@Data`, `@Builder`, `@RequiredArgsConstructor`)
- **MapStruct 1.6.3** for entity-to-DTO mapping
- **SpringDoc OpenAPI 2.7.0** for Swagger UI
- **JaCoCo 0.8.12** for code coverage
- **Spring Java Format 0.0.43** for code style enforcement

## Build & Run Commands

```bash
# Build (includes format validation and tests)
./mvnw clean install

# Run the application (available at http://localhost:8080)
./mvnw spring-boot:run

# Run tests only
./mvnw test

# Run tests with coverage report (output: target/site/jacoco/)
./mvnw clean test jacoco:report

# Format code (MUST run before committing - format validation runs at validate phase)
./mvnw spring-javaformat:apply

# Validate formatting without applying
./mvnw spring-javaformat:validate
```

## Critical: Code Formatting

The build uses `spring-javaformat-maven-plugin` which runs during the `validate` phase. **Builds will fail if code is not formatted correctly.** Always run `./mvnw spring-javaformat:apply` before committing. Key formatting rules:

- Tabs for indentation (not spaces)
- Spring Java Format conventions (similar to Spring Framework style)
- The formatter handles all style decisions automatically

## Project Structure

```
src/main/java/com/contact/calculator/
├── ContractRepaymentsCalculatorApplication.java  # Entry point
├── configs/                                       # @Configuration beans
│   ├── SecurityConfig.java                        # Spring Security filter chain
│   ├── OpenApiConfig.java                         # Swagger configuration
│   └── CalculatorProperties.java                  # @ConfigurationProperties for calculator
├── constants/
│   └── ValidationConstants.java                   # Static finals (MIN/MAX_AMOUNT, SCALE, etc.)
├── controller/
│   ├── CalculatorWebController.java               # MVC controller (Thymeleaf views)
│   └── CalculatorApiController.java               # REST API controller (/api/v1/...)
├── exception/
│   ├── EmailAlreadyExistsException.java           # Custom runtime exception
│   └── GlobalExceptionHandler.java                # @ControllerAdvice error handler
├── model/
│   ├── domain/                                    # Request/response DTOs with validation
│   │   ├── CustomerDetails.java
│   │   ├── DeviceDetails.java
│   │   └── PaymentResult.java
│   ├── dto/
│   │   └── CalculationResponse.java               # API response wrapper
│   ├── entities/                                  # JPA @Entity classes
│   │   ├── AbstractBaseEntity.java                # Base entity (id, timestamps, version)
│   │   ├── CustomerDetailsEntity.java             # User entity
│   │   └── RoleEntity.java                        # Role entity
│   └── mapper/
│       └── UserDetailsMapper.java                 # MapStruct mapper interface
├── repository/
│   ├── CustomerDetailsRepository.java             # Spring Data JPA
│   └── RoleRepository.java
└── service/
    ├── calculator/contract/repayments/
    │   └── CalculatorService.java                 # Core calculation logic
    └── user/detail/
        ├── CustomerManagement.java                # Interface
        ├── CustomerManagementImpl.java            # User registration/retrieval
        └── CustomerAuthImpl.java                  # UserDetailsService impl
```

### Resources

```
src/main/resources/
├── application.yaml              # Main config (H2, JPA, logging, SpringDoc)
├── application-dev.yaml          # Dev profile (H2 console enabled, debug logging)
├── api/api.yaml                  # OpenAPI 3.0.3 specification
└── templates/                    # Thymeleaf HTML templates
    ├── index.html                # Calculator form
    ├── login.html                # Login page
    ├── register.html             # Registration page
    └── results.html              # Calculation results
```

### Tests

```
src/test/java/com/contact/calculator/
├── ContractRepaymentsCalculatorApplicationTests.java  # Integration test
├── configs/TestSecurityConfig.java                    # Test security config
├── controller/CalculatorControllerTest.java           # @WebMvcTest controller tests
├── model/domain/PaymentResultTest.java                # Unit test
├── service/calculator/CalculatorServiceTest.java      # Unit tests with @ValueSource
└── service/user/CustomerAuthImplTest.java             # Auth service tests
```

Test config: `src/test/resources/application-test.yml`

## Architecture Patterns

- **Layered architecture**: Controller -> Service -> Repository -> Entity
- **Constructor injection** via Lombok `@RequiredArgsConstructor` (never field injection)
- **MapStruct** for entity <-> DTO conversion (compile-time code generation)
- **Builder pattern** via Lombok `@Builder` for object construction
- **Global exception handling** via `@ControllerAdvice` in `GlobalExceptionHandler`
- **Externalized configuration** via `@ConfigurationProperties` (e.g., `CalculatorProperties`)
- **Optimistic locking** via `@Version` in `AbstractBaseEntity`

## Naming Conventions

| Type | Convention | Example |
|------|-----------|---------|
| Controller | `*WebController`, `*ApiController` | `CalculatorWebController` |
| Service | `*Service`, `*Impl` | `CalculatorService`, `CustomerManagementImpl` |
| Repository | `*Repository` | `CustomerDetailsRepository` |
| Entity | `*Entity` | `CustomerDetailsEntity` |
| DTO/Domain | Descriptive name | `PaymentResult`, `CustomerDetails` |
| Mapper | `*Mapper` | `UserDetailsMapper` |
| Exception | `*Exception` | `EmailAlreadyExistsException` |
| Config | `*Config`, `*Properties` | `SecurityConfig`, `CalculatorProperties` |
| Constants | Utility class with `static final` | `ValidationConstants` |

## Key Configuration

- **Interest rate**: 6.5% (configurable via `app.calculator.interest-rate`)
- **Payment periods**: 12, 24, 36 months (configurable via `app.calculator.payment-periods`)
- **Database**: H2 in-memory (`jdbc:h2:mem:testdb`), DDL mode: `create-drop`
- **Server port**: 8080
- **Swagger UI**: `/swagger-ui.html`
- **API docs**: `/api-docs`
- **H2 Console**: `/h2-console` (disabled by default, enabled in dev profile)

## API Endpoints

### Web (Thymeleaf)
- `GET /` - Redirect to `/calculator`
- `GET /calculator` - Calculator form page
- `GET /calculate?amount=X` - Results page
- `GET /login` - Login page
- `GET /register` - Registration form
- `POST /register` - Submit registration

### REST API
- `GET /api/v1/contracts/repayments?amount=X` - Calculate repayments (JSON)
- `POST /api/v1/contracts/register` - Register user (JSON)

## Security Notes

- CSRF enabled with `CookieCsrfTokenRepository` (disabled for `/api/**` and `/h2-console/**`)
- All public endpoints and API routes are `permitAll()`
- Form login at `/login`, success redirects to `/calculator`
- BCrypt password encoding
- Session policy: `IF_REQUIRED`

## Deployment

- **Docker**: Multi-stage build (`maven:3.9-amazoncorretto-21` build, `amazoncorretto:21-alpine-jdk` runtime)
- **Kubernetes/Helm**: Charts in `helm-charts/` directory (1-5 replicas, HPA at 80% CPU/memory)
- **Health check**: `/actuator/health`

## Common Gotchas

- The `spring-javaformat:validate` goal runs during `validate` phase, so `mvn compile` and `mvn install` will fail if code is not formatted. Always run `./mvnw spring-javaformat:apply` first.
- Annotation processor order matters: MapStruct processor must be listed before Lombok in `pom.xml` `annotationProcessorPaths`, with `lombok-mapstruct-binding` included.
- The package is `com.contact.calculator` (not `com.contract`) - note the `contact` vs `contract` distinction.
- BigDecimal is used throughout for financial calculations - never use `double` or `float` for monetary values.
- `ValidationConstants` defines `MIN_AMOUNT` (100.00) and `MAX_AMOUNT` (100,000.00) - amounts must be within this range.
