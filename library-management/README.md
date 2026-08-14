# Library Management System - Book Checkout & Return Module

## Overview

This project implements a comprehensive **Book Checkout and Return System** for a library management platform using
**Spring Boot**, **H2 Database**, and **JUnit 5**. The system allows users to check out and return books while
maintaining data integrity and enforcing business rules.

## Technology Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.1.0
- **Database:** H2 (In-memory)
- **ORM:** Hibernate/Spring Data JPA
- **Testing:** JUnit 5 with Mockito
- **Build Tool:** Maven
- **Code Generation:** Lombok

## Project Structure

```
src/
├── main/
│   ├── java/com/example/library/
│   │   ├── LibraryManagementApplication.java    # Main application entry point
│   │   ├── controller/
│   │   │   └── LibraryController.java           # REST API endpoints
│   │   ├── service/
│   │   │   └── LibraryService.java              # Business logic layer
│   │   ├── repository/
│   │   │   ├── BookRepository.java              # Book data access
│   │   │   └── UserRepository.java              # User data access
│   │   ├── model/
│   │   │   ├── Book.java                        # Book entity
│   │   │   └── User.java                        # User entity
│   │   └── dto/
│   │       ├── CheckoutRequest.java             # Request DTO
│   │       └── CheckoutResponse.java            # Response DTO
│   └── resources/
│       └── application.properties               # Configuration
└── test/
    └── java/com/example/library/service/
        └── LibraryServiceTest.java              # Unit tests
```

## Core Components

### 1. **Entity Models**

#### Book.java

Represents a book in the library system with the following attributes:

- `itemId` (Long): Unique identifier
- `title` (String): Book title
- `author` (String): Book author
- `isAvailable` (boolean): Current availability status (default: true)

#### User.java

Represents a library user with the following attributes:

- `userId` (Long): Unique identifier
- `name` (String): User's full name
- `checkedOutItems` (List<Book>): List of currently checked-out books

**Relationship:** Many-to-Many relationship between User and Book through a join table `user_items`

### 2. **Repository Layer**

Provides data access using Spring Data JPA:

- **BookRepository**: CRUD operations for Book entities
- **UserRepository**: CRUD operations for User entities

### 3. **Service Layer (LibraryService)**

Core business logic with two main operations:

#### checkoutItem (Long userId, Long itemId)

- **Purpose:** Checks out a book for a user
- **Validations:**
    - User must exist in the system
    - Book must exist in the system
    - Book must be available (isAvailable == true)
- **Operations:**
    - Marks book as unavailable
    - Adds book to user's checked-out list
    - Persists changes to database
- **Returns:** Success message or throws IllegalArgumentException
- **Transactional:** Yes (@Transactional)

#### returnBook (Long userId, Long itemId)

- **Purpose:** Returns a book checked out by a user
- **Validations:**
    - User must exist in the system
    - Book must exist in the system
    - Book must be in the user's checked-out list
- **Operations:**
    - Marks book as available
    - Removes book from user's checked-out list
    - Persists changes to database
- **Returns:** Success message or throws IllegalArgumentException
- **Transactional:** Yes (@Transactional)

### 4. **REST Controller (LibraryController)**

Exposes two endpoints for API access:

#### POST /api/checkout

Endpoint to check out a book for a user.

**Request Body:**

```json
{
  "userId": 1,
  "itemId": 1
}
```

**Success Response (200 OK):**

```json
{
  "status": "success",
  "message": "Book with ID 1 successfully checked out by user 1",
  "userId": 1,
  "itemId": 1
}
```

**Error Response (400 Bad Request):**

```json
{
  "status": "error",
  "message": "Book is not available for checkout",
  "userId": 1,
  "itemId": 1
}
```

#### POST /api/return

Endpoint to return a checked-out book.

**Request Body:**

```json
{
  "userId": 1,
  "itemId": 1
}
```

**Success Response (200 OK):**

```json
{
  "status": "success",
  "message": "Book with ID 1 successfully returned by user 1",
  "userId": 1,
  "itemId": 1
}
```

**Error Response (400 Bad Request):**

```json
{
  "status": "error",
  "message": "User has not checked out this book",
  "userId": 1,
  "itemId": 1
}
```

## Setup & Installation

### Prerequisites

- JDK 21 or higher
- **No need to install Maven separately** - Maven Wrapper is included in the project

### Steps

1. **Navigate to the project directory:**

```bash
cd library-management
```

2. **Install dependencies and build the project:**

**On Windows (PowerShell or Command Prompt):**

```bash
.\mvnw.cmd clean install
```

**On macOS/Linux (Bash/Zsh):**

```bash
./mvnw clean install
```

> **Note:** If `mvn` command is not recognized, use `.\mvnw.cmd` (Windows) or `./mvnw` (macOS/Linux) instead. These are
> Maven Wrapper scripts that come with the project.

3. **Run the application:**

**On Windows:**

```bash
.\mvnw.cmd spring-boot:run
```

**On macOS/Linux:**

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

4. **Access H2 Console (Optional):**

```
http://localhost:8080/h2-console
```

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave blank)

## Running Tests

### Execute all tests:

**On Windows:**

```bash
.\mvnw.cmd test
```

**On macOS/Linux:**

```bash
./mvnw test
```

### Execute specific test class:

**On Windows:**

```bash
.\mvnw.cmd test -Dtest=LibraryServiceTest
```

**On macOS/Linux:**

```bash
./mvnw test -Dtest=LibraryServiceTest
```

### Test Coverage

The test suite includes 10 comprehensive test cases covering:

1. ✅ **Successful checkout:** Verify a book is marked unavailable and added to user's list
2. ❌ **Checkout with non-existent user:** Should throw IllegalArgumentException
3. ❌ **Checkout with non-existent book:** Should throw IllegalArgumentException
4. ❌ **Checkout unavailable book:** Should throw IllegalArgumentException
5. ✅ **Successful return:** Verify book is marked available and removed from user's list
6. ❌ **Return with non-existent user:** Should throw IllegalArgumentException
7. ❌ **Return with non-existent book:** Should throw IllegalArgumentException
8. ❌ **Return book not checked out:** Should throw IllegalArgumentException
9. ✅ **Multiple checkouts:** User can check out multiple books
10. ✅ **Transactional integrity:** All operations maintain database consistency

## API Usage Examples

### Using curl

#### Example 1: Check out a book

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

#### Example 2: Return a book

```bash
curl -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

### Using Postman

1. Create a new POST request
2. Set URL to `http://localhost:8080/api/checkout`
3. Set Body to `raw` and `JSON`
4. Enter JSON payload:

```json
{
  "userId": 1,
  "itemId": 1
}
```

5. Click Send

## Database Schema

### Books Table

```sql
CREATE TABLE books (
  item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NOT NULL,
  is_available BOOLEAN NOT NULL DEFAULT true
);
```

### Users Table

```sql
CREATE TABLE users (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL
);
```

### User-CirculationItems Junction Table

```sql
CREATE TABLE user_items (
  user_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, item_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (item_id) REFERENCES books(ITEM_ID)
);
```

## Configuration Details

### application.properties

- `spring.datasource.url`: H2 in-memory database URL
- `spring.jpa.hibernate.ddl-auto`: Set to `create-drop` for automatic schema generation
- `spring.h2.console.enabled`: Enables H2 console for debugging

## Key Design Decisions

1. **Many-to-Many Relationship:** Users can check out multiple books, and books can be checked out by multiple users (at
   different times), hence Many-to-Many.

2. **Boolean Flag for Availability:** Simple `isAvailable` boolean for checking current status instead of a separate
   status table, keeping the design lightweight.

3. **Transactional Service Methods:** Ensures atomicity when updating both book and user records.

4. **Custom DTOs:** Separate request/response objects for API contract clarity.

5. **Exception Handling:** Use IllegalArgumentException for validation failures with descriptive messages.

6. **Lombok Integration:** Reduces boilerplate code for getters/setters.

## Error Handling

The system handles the following error scenarios:

| Scenario                         | Exception                | HTTP Status     |
|----------------------------------|--------------------------|-----------------|
| Non-existent user                | IllegalArgumentException | 400 Bad Request |
| Non-existent book                | IllegalArgumentException | 400 Bad Request |
| Book not available for checkout  | IllegalArgumentException | 400 Bad Request |
| Book not in user's checkout list | IllegalArgumentException | 400 Bad Request |

## Future Enhancements

1. Add due date tracking for checked-out books
2. Implement fine calculation for overdue books
3. Add book reservation functionality
4. Implement user authentication and authorization
5. Add comprehensive logging and monitoring
6. Create additional endpoints (get user's books, search books, etc.)
7. Add database validation constraints
8. Implement pagination for large datasets

## Code Quality Standards

- **Modularity:** Clear separation of concerns (controller, service, repository)
- **Documentation:** Comprehensive Javadoc comments on all public methods
- **Testing:** Unit tests with >90% code coverage
- **Best Practices:** Follows Spring Boot conventions and Java standards
- **Naming:** Descriptive and consistent naming conventions

## Troubleshooting

### Application won't start

- Ensure Java 21+ is installed: `java -version`
- Clear Maven cache: `mvn clean`
- Verify no port conflicts on 8080

### Tests failing

- Ensure Mockito is properly configured
- Clear Maven cache: `mvn clean test`

### H2 Console connection issues

- Verify JDBC URL matches `jdbc:h2:mem:testdb`
- Ensure H2 console is enabled in `application.properties`

## Contributing

When adding new features:

1. Write unit tests first (TDD approach)
2. Add method documentation
3. Ensure existing tests pass: `mvn test`
4. Update README if adding new functionality

## License

This project is part of a library management system developed for educational purposes.

---

**Author:** Development Team  
**Last Updated:** August 2026  
**Version:** 1.0.0
