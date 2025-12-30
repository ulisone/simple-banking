# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Start Oracle database (required before running app)
docker-compose up -d

# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.financial.simplebanking.SomeTestClass"

# Run a single test method
./gradlew test --tests "com.financial.simplebanking.SomeTestClass.testMethod"
```

**Note**: If `gradlew` is missing, generate it with `gradle wrapper`.

## Architecture Overview

This is a Spring Boot banking application with JWT authentication, following a layered architecture:

```
Controller → Service → Repository → Entity (JPA)
     ↓
    DTO
```

### Key Layers

- **Controllers** (`controller/`): REST endpoints for Auth, Account, and Transaction operations
- **Services** (`service/`): Business logic with `@Transactional` support
- **Repositories** (`repository/`): Spring Data JPA interfaces
- **Models** (`model/`): JPA entities - `User`, `Account`, `Transaction`
- **DTOs** (`dto/`): Request/Response objects for API communication

### Security Flow

1. `SecurityConfig` configures stateless JWT-based authentication
2. `JwtAuthenticationFilter` intercepts requests and validates tokens
3. `JwtService` handles token generation and parsing
4. `User` entity implements `UserDetails` for Spring Security integration
5. Public endpoints: `/api/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`

### Batch Processing

- `BatchConfig`: Defines Spring Batch job for daily interest calculation (2% annual rate)
- `JobScheduler`: Triggers `dailyInterestJob` at 2:00 AM
- Uses JPA paging reader with chunk size of 100

### Database

- Oracle Database via Docker (`gvenzl/oracle-free`)
- Connection: `localhost:1521/FREE`, user: `bankuser`
- Hibernate `ddl-auto=update` for schema management
- Entities use Oracle sequences for ID generation

### Transaction Handling

`TransactionService` enforces account ownership validation - users can only access their own accounts. Transfer operations create paired transaction records (debit/credit) within a single `@Transactional` boundary.
