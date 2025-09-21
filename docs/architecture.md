# Car Rental System Architecture

## System Overview
A RESTful Car Rental reservation system built with Spring Boot 3.x, following Clean/Hexagonal Architecture principles with strict YAGNI approach.

## Business Context
The system manages car reservations with:
- 3 car types: SEDAN, SUV, VAN
- Fixed inventory counts per type (database-configured)
- Date range-based reservations with availability validation
- Simple ACTIVE/INACTIVE reservation states
- Overlap prevention through interval validation

## Core Domain Logic

### Availability Calculation
```
For a given car type and date range [startDate, endDate]:
1. Get total inventory count for car type
2. Find all ACTIVE reservations that overlap with requested period
3. Calculate max concurrent reservations during the period
4. Available = TotalInventory - MaxConcurrentReservations
5. Reject if Available < 1
```

### Overlap Detection Rules
- Two reservations overlap if: startDate1 < endDate2 AND startDate2 < endDate1
- System must validate NO overbooking occurs for any day in the period
- Use interval intersection logic for precise availability checking

## Architecture Style
**Clean Architecture (Hexagonal Architecture)** with pragmatic simplification:
- **Domain Layer**: Core business logic, entities, value objects
- **Application Layer**: Use cases, orchestration
- **Infrastructure Layer**: Database persistence, external integrations  
- **Presentation Layer**: REST controllers, request/response handling

## Technology Stack
- **Runtime**: Java 21 LTS
- **Framework**: Spring Boot 3.2.x
- **Database**: PostgreSQL with JOOQ for type-safe queries
- **Migration**: Liquibase
- **Build Tool**: Maven
- **Testing**: JUnit 5, AssertJ, Mockito, TestContainers

## Data Model (Simplified)

### Tables
```sql
-- Car inventory by type
car_inventory:
- id: SERIAL PRIMARY KEY
- car_type: VARCHAR(10) NOT NULL UNIQUE (SEDAN, SUV, VAN)
- total_count: INTEGER NOT NULL CHECK (total_count >= 0)
- created_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
- updated_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

-- Reservation records  
reservations:
- id: SERIAL PRIMARY KEY
- car_type: VARCHAR(10) NOT NULL
- customer_name: VARCHAR(255) NOT NULL
- start_datetime: TIMESTAMP NOT NULL
- end_datetime: TIMESTAMP NOT NULL  
- status: VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'
- created_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
- updated_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

-- Constraints:
- CHECK (end_datetime > start_datetime)
- INDEX on (car_type, start_datetime, end_datetime) for overlap queries
- INDEX on status for filtering
```

## API Design (Simplified REST)

### Endpoints
```
GET    /api/v1/cars/availability?carType=SEDAN&startDate=2025-01-15&endDate=2025-01-17
POST   /api/v1/reservations
GET    /api/v1/reservations/{id}
PUT    /api/v1/reservations/{id}/cancel
GET    /api/v1/reservations
```

### Data Transfer
```java
// Single set of DTOs shared between layers (pragmatic approach)
public record CreateReservationRequest(
    String carType,
    String customerName,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime
) {}

public record ReservationResponse(
    Long id,
    String carType,
    String customerName,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    String status,
    LocalDateTime createdAt
) {}

public record AvailabilityResponse(
    String carType,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    int availableCount,
    int totalCount
) {}
```

## Package Structure (Clean Architecture)
```
src/main/java/com/rental/car/
├── domain/
│   ├── model/          # Entities: Reservation, CarInventory
│   ├── service/        # Domain services: AvailabilityCalculator
│   └── port/          # Repository interfaces
│       ├── in/        # Use case interfaces
│       └── out/       # Repository interfaces
├── application/
│   ├── usecase/       # ReservationService, AvailabilityService
│   └── mapper/        # DTO mapping
├── infrastructure/
│   ├── persistence/   # JOOQ repository implementations
│   └── config/        # Spring configurations
└── presentation/
    ├── rest/          # REST controllers
    └── dto/           # Request/Response DTOs
```

## Quality Attributes

### Performance
- Sub-200ms API response time (p95)
- Efficient overlap queries using proper indexing
- Connection pooling for database access

### Reliability
- Transactional consistency for reservations
- Comprehensive input validation
- Structured error responses

### Maintainability
- 80%+ unit test coverage
- TDD implementation approach
- Clean architecture boundaries

## Development Standards
- TDD approach with unit-first testing
- 80%+ code coverage requirement
- Clean code principles (SOLID, DRY)
- Constructor dependency injection
- Java 21 modern features (Records, Pattern Matching)

## Database Setup Instructions
```bash
# 1. Create PostgreSQL database
createdb -U postgres car_rental

# 2. Run Liquibase migrations  
./mvnw liquibase:update

# 3. Generate JOOQ classes
./mvnw jooq-codegen:generate

# 4. Insert initial car inventory data
psql -U postgres -d car_rental -f src/main/resources/db/data/initial-inventory.sql
```

## Application Startup
```bash
# Start the application
./mvnw spring-boot:run

# API will be available at:
http://localhost:8080/api/v1

# API documentation at:
http://localhost:8080/swagger-ui.html
```

## Core Business Rules
1. End datetime must be after start datetime
2. Customer name is required and non-empty
3. Car type must be one of: SEDAN, SUV, VAN
4. No overlapping reservations can exceed available inventory
5. Only ACTIVE reservations can be cancelled (status -> INACTIVE)
6. Reservations cannot be modified, only cancelled

## Error Handling
- Global exception handler with structured error responses
- Proper HTTP status codes (400, 404, 409, 500)
- Validation error details with field-level messages
- Request correlation IDs for tracing