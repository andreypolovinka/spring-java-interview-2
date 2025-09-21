# Car Rental System - Sprint Backlog

## Sprint Goal
Implement a minimal viable Car Rental reservation system with REST API, PostgreSQL persistence, and comprehensive unit tests following TDD approach.

## User Stories

### Epic: Car Inventory Management
**US-001: View Car Availability**
- **Story**: As a customer, I want to check car availability for a specific type and date range so that I know if I can make a reservation
- **Acceptance Criteria**:
  - API endpoint accepts car type, start datetime, end datetime
  - Returns available count considering existing ACTIVE reservations
  - Validates that end datetime is after start datetime
  - Fast response time (< 200ms)
- **Story Points**: 5
- **Priority**: High
- **Status**: To Do

### Epic: Reservation Management
**US-002: Create Car Reservation**
- **Story**: As a customer, I want to reserve a car of a specific type for a date range so that I can secure a vehicle
- **Acceptance Criteria**:
  - Customer can specify car type, customer name, start datetime, end datetime
  - System validates datetime range (end > start)
  - System checks availability and prevents overbooking
  - Reservation gets unique ID and ACTIVE status
  - Returns 409 Conflict if no cars available for the period
- **Story Points**: 8
- **Priority**: High
- **Status**: To Do

**US-003: View Reservation Details**
- **Story**: As a customer, I want to view my reservation details so that I can confirm booking information
- **Acceptance Criteria**:
  - GET endpoint returns reservation by ID
  - Includes all reservation details (car type, dates, status, customer name)
  - Returns 404 for non-existent reservations
- **Story Points**: 2
- **Priority**: Medium
- **Status**: To Do

**US-004: Cancel Reservation**
- **Story**: As a customer, I want to cancel my reservation so that I can change my plans
- **Acceptance Criteria**:
  - PUT endpoint changes reservation status to INACTIVE
  - Only ACTIVE reservations can be cancelled
  - Returns updated reservation details
  - Returns 409 if trying to cancel already INACTIVE reservation
- **Story Points**: 3
- **Priority**: Medium
- **Status**: To Do

**US-005: List All Reservations**
- **Story**: As a system admin, I want to view all reservations so that I can monitor system usage
- **Acceptance Criteria**:
  - GET endpoint returns all reservations (no pagination for now)
  - Optional filter by status query parameter
  - Sort by creation date (newest first)
- **Story Points**: 3
- **Priority**: Low
- **Status**: To Do

## Technical Tasks

### Setup & Infrastructure
**TECH-001: Project Setup**
- Initialize Spring Boot 3.x project with Maven
- Configure dependencies (Spring Web, JOOQ, Liquibase, PostgreSQL)
- Set up Clean Architecture package structure
- Configure quality plugins (JaCoCo, SpotBugs, PMD, Checkstyle)
- **Effort**: 2 hours
- **Status**: To Do

**TECH-002: Database Schema**
- Create Liquibase changelog structure
- Design car_inventory and reservations tables
- Add proper indexes for overlap queries
- Create initial data seed scripts
- **Effort**: 3 hours
- **Status**: To Do

**TECH-003: JOOQ Setup**
- Configure JOOQ code generation plugin
- Set up DSLContext configuration
- Generate initial JOOQ classes from schema
- **Effort**: 2 hours
- **Status**: To Do

### Domain Layer (TDD Approach)
**TECH-004: Domain Entities**
- Create Reservation entity with business validation
- Create CarInventory entity  
- Implement CarType enum
- Add value objects for ReservationId, etc.
- **Tests**: Unit tests for all domain logic (90%+ coverage)
- **Effort**: 4 hours
- **Status**: To Do

**TECH-005: Domain Services**
- Implement AvailabilityCalculator with overlap detection logic
- Create reservation validation services
- Add datetime range validation
- **Tests**: Comprehensive unit tests for overlap scenarios
- **Effort**: 4 hours
- **Status**: To Do

### Infrastructure Layer
**TECH-006: Repository Implementation**
- Implement ReservationRepository with JOOQ
- Implement CarInventoryRepository
- Create complex availability queries with proper overlap detection
- **Tests**: Integration tests with TestContainers
- **Effort**: 6 hours
- **Status**: To Do

### Application Layer
**TECH-007: Use Case Services**
- Create ReservationService for reservation operations
- Implement AvailabilityService for availability checking
- Add transaction management
- **Tests**: Unit tests with mocked repositories
- **Effort**: 4 hours
- **Status**: To Do

### Presentation Layer
**TECH-008: REST Controllers**
- Create ReservationController with CRUD operations
- Implement AvailabilityController
- Add proper HTTP status codes and error responses
- **Tests**: MockMvc integration tests
- **Effort**: 5 hours
- **Status**: To Do

**TECH-009: Error Handling**
- Global exception handler with structured responses
- Validation error mapping
- Domain exception translation to HTTP status codes
- **Tests**: Error scenario testing
- **Effort**: 3 hours
- **Status**: To Do

### Testing & Quality
**TECH-010: Unit Test Suite**
- Domain layer tests (90%+ coverage)
- Service layer tests with comprehensive mocking
- Test data builders and utilities
- **Target**: 80%+ overall coverage
- **Effort**: 6 hours
- **Status**: To Do

**TECH-011: Integration Testing**
- REST endpoint tests with TestContainers
- Database integration tests
- End-to-end reservation flow testing
- **Effort**: 4 hours
- **Status**: To Do

### Documentation
**TECH-012: API Documentation**
- OpenAPI 3.0 specification
- SpringDoc integration
- API endpoint documentation
- **Effort**: 2 hours
- **Status**: To Do

## Definition of Done
- [ ] Feature implemented according to acceptance criteria
- [ ] Unit tests written first (TDD approach) with 80%+ coverage
- [ ] Integration tests for REST endpoints
- [ ] Code follows Clean Architecture principles
- [ ] All quality gates passing (SpotBugs, PMD, Checkstyle, JaCoCo)
- [ ] Manual testing completed
- [ ] Performance benchmarks met (API < 200ms)
- [ ] Documentation updated
- [ ] No critical code smells

## Sprint Capacity
- **Total Story Points**: 21
- **Total Technical Hours**: 45 hours
- **Estimated Duration**: 2 weeks
- **Team Velocity**: 20-25 points per sprint

## Technical Dependencies
- **TECH-002** → **TECH-003** (Schema before JOOQ generation)
- **TECH-003** → **TECH-006** (JOOQ classes before repositories)
- **TECH-004** → **TECH-005** (Entities before domain services)
- **TECH-005** → **TECH-007** (Domain services before use cases)
- **TECH-006** + **TECH-007** → **TECH-008** (Services before controllers)

## Risk & Mitigation
- **Risk**: Complex overlap detection logic might be bug-prone
  - **Mitigation**: Comprehensive unit tests for all edge cases, TDD approach
- **Risk**: JOOQ learning curve might slow development
  - **Mitigation**: Start with simple queries, refer to documentation
- **Risk**: PostgreSQL setup complexity
  - **Mitigation**: Use TestContainers for consistent test environment

## Success Criteria
- All API endpoints functional and tested
- Zero reservation overbooking possible
- Fast availability queries (< 200ms)
- 80%+ test coverage achieved
- Clean Architecture boundaries maintained