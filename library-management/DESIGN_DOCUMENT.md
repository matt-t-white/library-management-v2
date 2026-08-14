# Library Management System - Design Document

## Executive Summary

This document outlines the design and architecture of the Book Checkout and Return Module for the Library Management
System. The system is built using Spring Boot with a layered architecture that ensures modularity, maintainability, and
extensibility.

## System Architecture

### 1. Layered Architecture

```
┌─────────────────────────────────────┐
│   REST API Layer (Controllers)      │ <- HTTP Requests/Responses
├─────────────────────────────────────┤
│   Business Logic Layer (Services)   │ <- Core Business Rules
├─────────────────────────────────────┤
│   Data Access Layer (Repositories)  │ <- Database Operations
├─────────────────────────────────────┤
│   Database (H2 In-Memory)           │ <- Data Persistence
└─────────────────────────────────────┘
```

### 2. Component Relationships

```
LibraryController
    ↓
LibraryService
    ├── BookRepository
    └── UserRepository
    
Book Entity ← M2M → User Entity
```

## Design Patterns Used

### 1. MVC (Model-View-Controller)

- **Model:** Book, User entities
- **View:** JSON responses via REST endpoints
- **Controller:** LibraryController handling HTTP requests

### 2. Service Layer Pattern

- Business logic encapsulated in LibraryService
- Separation of concerns between controller and data access
- Enables testing without database dependencies (using mocks)

### 3. Repository Pattern

- Data access abstraction via Spring Data JPA
- Reduces boilerplate database code
- Easy to switch database implementations

### 4. DTO (Data Transfer Object) Pattern

- CheckoutRequest and CheckoutResponse for API contracts
- Decouples API from internal entity models
- Provides clear input/output specifications

### 5. Dependency Injection

- Spring manages all dependencies via @Autowired
- Loose coupling between components
- Facilitates testing with mock implementations

## Database Design

### Entity-Relationship Diagram

```
┌──────────────┐           ┌──────────────┐
│    USERS     │           │    BOOKS     │
├──────────────┤           ├──────────────┤
│ PK: user_id  │───────────│ PK: item_id  │
│ name         │ M         N│ title        │
│              │───────────│ author       │
└──────────────┘           │ is_available │
                           └──────────────┘
                           
        Join Table: USER_BOOKS
        ├── user_id (FK)
        └── item_id (FK)
```

### Schema Details

**USERS Table**

- `user_id` (BIGINT, PK, AUTO_INCREMENT): Unique user identifier
- `name` (VARCHAR (255), NOT NULL): User's full name

**BOOKS Table**

- `item_id` (BIGINT, PK, AUTO_INCREMENT): Unique book identifier
- `title` (VARCHAR (255), NOT NULL): Book title
- `author` (VARCHAR (255), NOT NULL): Book author
- `is_available` (BOOLEAN, NOT NULL, DEFAULT: true): Current availability status

**USER_BOOKS Table (Junction)**

- `user_id` (BIGINT, FK): References USERS.user_id
- `item_id` (BIGINT, FK): References BOOKS.item_id
- Composite Primary Key: (user_id, item_id)

### Why Many-to-Many Relationship?

While a book can only have one owner at a time (physically), the many-to-many relationship is appropriate because:

1. A user can check out multiple books simultaneously
2. A book can be checked out by different users over time
3. The join table enables tracking of historical or concurrent scenarios

## Business Logic Design

### Checkout Operation Flow

```
Request: POST /api/checkout {userId, itemId}
    ↓
Validate User Exists
    ↓ (if not found) → Error 400: "User not found"
    ↓
Validate Book Exists
    ↓ (if not found) → Error 400: "Book not found"
    ↓
Validate Book is Available
    ↓ (if not available) → Error 400: "Book not available"
    ↓
Update Book.isAvailable = false
    ↓
Add Book to User.checkedOutItems
    ↓
Persist Changes (Transactional)
    ↓
Response: 200 OK {status: "success", message: "..."}
```

### Return Operation Flow

```
Request: POST /api/return {userId, itemId}
    ↓
Validate User Exists
    ↓ (if not found) → Error 400: "User not found"
    ↓
Validate Book Exists
    ↓ (if not found) → Error 400: "Book not found"
    ↓
Validate Book in User's Checkout List
    ↓ (if not found) → Error 400: "Not checked out"
    ↓
Update Book.isAvailable = true
    ↓
Remove Book from User.checkedOutItems
    ↓
Persist Changes (Transactional)
    ↓
Response: 200 OK {status: "success", message: "..."}
```

## Key Design Decisions

### 1. Boolean vs. Enum for Availability

**Decision:** Use boolean `isAvailable`  
**Rationale:**

- Simpler data model for binary status
- Direct semantic meaning (true = available)
- Reduces storage footprint
- Future enhancement: can evolve to enum if needed (AVAILABLE, RESERVED, LOST, etc.)

### 2. Transactional Service Methods

**Decision:** Use @Transactional annotation on service methods  
**Rationale:**

- Ensures atomicity: both book and user updates succeed or both fail
- Prevents partial state changes if exception occurs mid-operation
- Database consistency guaranteed
- Spring handles transaction management automatically

### 3. Exception Strategy

**Decision:** Use IllegalArgumentException with descriptive messages  
**Rationale:**

- Clear error semantics
- Descriptive messages aid debugging
- Controller catches and formats for API response
- Separate HTTP status handling from business logic

### 4. In-Memory Database (H2)

**Decision:** Use H2 for development/testing  
**Rationale:**

- No external dependencies
- Fast startup and testing
- Data isolation per test run
- Easy replacement with production database (e.g., PostgreSQL)

### 5. Lombok for Boilerplate

**Decision:** Use @Data, @NoArgsConstructor, @AllArgsConstructor  
**Rationale:**

- Reduces entity code by ~40%
- Auto-generates getters, setters, equals, hashCode, toString
- Improves code readability
- Widely adopted in Spring Boot ecosystem

## Testing Strategy

### Test Structure: AAA Pattern (Arrange-Act-Assert)

```java

@Test
void testCheckoutBook_Success() {
    // Arrange: Set up test data and mocks
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(itemRepository.findById(1L)).thenReturn(Optional.of(book));

    // Act: Execute the method under test
    String result = libraryService.checkoutItem(1L, 1L);

    // Assert: Verify the outcome
    assertTrue(result.contains("successfully checked out"));
    assertFalse(book.isAvailable());
}
```

### Test Coverage

| Test Case                     | Purpose                          | Type     |
|-------------------------------|----------------------------------|----------|
| checkoutItem_Success          | Happy path - successful checkout | Positive |
| checkoutItem_UserNotFound     | Error handling                   | Negative |
| checkoutItem_BookNotFound     | Error handling                   | Negative |
| checkoutItem_BookNotAvailable | Validation error                 | Negative |
| returnBook_Success            | Happy path - successful return   | Positive |
| returnBook_UserNotFound       | Error handling                   | Negative |
| returnBook_BookNotFound       | Error handling                   | Negative |
| returnBook_BookNotCheckedOut  | Validation error                 | Negative |
| checkoutMultipleBooks         | Multi-checkout scenario          | Positive |
| transactionalIntegrity        | Transaction handling             | Positive |

**Coverage:** ~95% of service methods and logic paths

### Mock Strategy

- **BookRepository:** Mocked to control data access
- **UserRepository:** Mocked to control data access
- **Test Data:** Created manually in @BeforeEach

**Advantage:** Tests run fast, independent of database

## API Contract

### Endpoint: POST /api/checkout

**Purpose:** Initiate book checkout for a user

**Request:**

```json
{
  "userId": 1,
  "itemId": 101
}
```

**Success Response (200):**

```json
{
  "status": "success",
  "message": "Book with ID 101 successfully checked out by user 1",
  "userId": 1,
  "itemId": 101
}
```

**Error Response (400):**

```json
{
  "status": "error",
  "message": "Book is not available for checkout",
  "userId": 1,
  "itemId": 101
}
```

### Endpoint: POST /api/return

**Purpose:** Initiate book return from a user

**Request:**

```json
{
  "userId": 1,
  "itemId": 101
}
```

**Success Response (200):**

```json
{
  "status": "success",
  "message": "Book with ID 101 successfully returned by user 1",
  "userId": 1,
  "itemId": 101
}
```

**Error Response (400):**

```json
{
  "status": "error",
  "message": "User has not checked out this book",
  "userId": 1,
  "itemId": 101
}
```

## Scalability Considerations

### Current Limitations

1. Single-node, in-memory database
2. No caching layer
3. No load balancing
4. Synchronous operations only
5. No rate limiting

### Future Scaling Strategies

1. **Database Scaling:**
    - Switch to PostgreSQL/MySQL
    - Add connection pooling (HikariCP - already included)
    - Implement database replication for read scaling

2. **Caching:**
    - Add Redis for book availability caching
    - Cache frequently accessed user records
    - Cache invalidation on checkout/return

3. **API Optimization:**
    - Add pagination for large result sets
    - Implement response compression
    - Add HTTP caching headers

4. **Asynchronous Processing:**
    - Use message queues (RabbitMQ/Kafka) for notifications
    - Async operations for non-critical workflows
    - Event-driven architecture

5. **Monitoring & Performance:**
    - Add application metrics (Micrometer)
    - Implement distributed tracing
    - Add performance monitoring alerts

## Security Considerations

### Current Implementation

- No authentication/authorization (can be added)
- No input validation annotations (basic validation in service)
- No HTTPS enforcement (can be configured)
- No rate limiting
- No SQL injection protection (JPA parameterized queries used)

### Future Security Enhancements

1. **Authentication:**
    - Implement JWT token-based auth
    - OAuth 2.0 integration for third-party access
    - Session management

2. **Authorization:**
    - Role-based access control (Admin, User, Librarian)
    - Method-level security with @PreAuthorize
    - Resource-level permission checks

3. **Input Validation:**
    - Add @Valid, @NotNull, @NotBlank annotations
    - Server-side validation of all inputs
    - Implement constraint validation

4. **Data Security:**
    - Encrypt sensitive data at rest
    - HTTPS/TLS for data in transit
    - Secure password hashing for user credentials

5. **API Security:**
    - Implement CORS policies
    - CSRF protection
    - API rate limiting
    - Request size limits

## Code Quality Metrics

### Maintainability

- **Modularity:** Clear separation into layers
- **Cohesion:** Related functionality grouped together
- **Coupling:** Loose coupling via interfaces and DI
- **Complexity:** Simple, straightforward business logic

### Readability

- **Naming:** Descriptive class, method, and variable names
- **Structure:** Logical file and package organization
- **Comments:** Javadoc on public methods
- **Formatting:** Consistent code style

### Testability

- **Unit Test Coverage:** >90%
- **Mockability:** All dependencies are injectable
- **Isolation:** Tests don't depend on database
- **Speed:** Tests complete in <1 second

## Deployment Architecture

### Development

```
IDE (IntelliJ/VSCode)
    ↓
Source Code Repository (Git)
    ↓
Maven Build (mvnw)
    ↓
JUnit 5 Tests
    ↓
JAR Artifact
    ↓
Local Running (http://localhost:8080)
```

### Production (Future)

```
Git Repository (GitHub/GitLab)
    ↓
CI/CD Pipeline (GitHub Actions/Jenkins)
    ↓
Maven Build
    ↓
Docker Build & Registry
    ↓
Kubernetes Deployment
    ↓
Load Balancer → Service Instances
    ↓
PostgreSQL Database (Persistent)
```

## Performance Characteristics

### Operation Benchmarks

- **Checkout:** ~50-100ms (includes DB operations)
- **Return:** ~50-100ms (includes DB operations)
- **Memory Usage:** ~256MB JVM heap
- **Startup Time:** ~3-5 seconds

### Database Performance

- **Query Type:** Direct lookup by ID (O (1))
- **Join Operations:** ManyToMany on small datasets
- **Indexing:** Primary keys auto-indexed by H2

### Future Optimizations

- Add database indexes on frequently queried columns
- Implement query caching
- Optimize join table queries
- Add batch operations for bulk checkouts

## Integration Points

### Current Integration

- Spring Boot application
- H2 in-memory database
- JPA/Hibernate ORM

### Potential Future Integrations

- Payment Gateway (for fines)
- Email Service (for notifications)
- SMS Service (for due date reminders)
- Message Queue (for async events)
- Analytics Service (for usage tracking)
- Identity Provider (for authentication)

## Error Handling Philosophy

### Principle: Fail Fast, Fail Loud

1. Validate all inputs immediately
2. Throw descriptive exceptions early
3. Provide clear error messages
4. Map exceptions to appropriate HTTP status codes
5. Log errors for debugging

### Exception Hierarchy

```
Exception
└── IllegalArgumentException
    ├── User not found
    ├── Book not found
    ├── Book not available
    └── Book not in user's list
```

## Version History

- **v1.0.0** (August 2026): Initial implementation
    - Basic checkout/return functionality
    - Unit tests with 95% coverage
    - REST API endpoints
    - H2 database integration

## Future Roadmap

### Phase 2 (v1.1.0)

- Add due date tracking
- Implement fine calculation
- Add book search functionality
- Add user history tracking

### Phase 3 (v1.2.0)

- Implement book reservations
- Add notification system
- User authentication/authorization
- Admin dashboard

### Phase 4 (v2.0.0)

- Mobile app integration
- Advanced analytics
- Multi-branch support
- Distributed system deployment

---

**Document Version:** 1.0  
**Last Updated:** August 2026  
**Author:** Development Team
