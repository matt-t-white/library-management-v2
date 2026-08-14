# API Usage Guide - Library Management System

## Quick Start

### 1. Start the Application

```bash
cd library-management
./mvnw spring-boot:run
```

Application will be available at: `http://localhost:8080`

### 2. Test the API

#### Using cURL

**Checkout a Book:**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "itemId": 1
  }'
```

**Return a Book:**

```bash
curl -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "itemId": 1
  }'
```

#### Using Postman

1. Create new request
2. Set method to `POST`
3. Enter URL: `http://localhost:8080/api/checkout`
4. Go to "Body" tab → select "raw" → select "JSON"
5. Paste:

```json
{
  "userId": 1,
  "itemId": 1
}
```

6. Click "Send"

## API Endpoints Reference

### Checkout Book

- **Endpoint:** `POST /api/checkout`
- **Description:** Check out a book for a user
- **Content-Type:** `application/json`
- **Status Codes:** 200 (Success), 400 (Error)

### Return Book

- **Endpoint:** `POST /api/return`
- **Description:** Return a checked-out book
- **Content-Type:** `application/json`
- **Status Codes:** 200 (Success), 400 (Error)

## Sample Workflows

### Workflow 1: Complete Checkout and Return

**Step 1: Checkout Book**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

**Response:**

```json
{
  "status": "success",
  "message": "Book with ID 1 successfully checked out by user 1",
  "userId": 1,
  "itemId": 1
}
```

**Step 2: Return Book**

```bash
curl -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

**Response:**

```json
{
  "status": "success",
  "message": "Book with ID 1 successfully returned by user 1",
  "userId": 1,
  "itemId": 1
}
```

### Workflow 2: Multiple Checkouts by Same User

**Checkout Book 1:**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

**Checkout Book 2:**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 2}'
```

Both books are now checked out to user 1.

**Return Book 1:**

```bash
curl -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

User 1 still has Book 2 checked out.

## Error Handling Guide

### Error 1: User Not Found

**Request:**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": -1, "itemId": 1}'
```

**Response (400):**

```json
{
  "status": "error",
  "message": "User not found with ID: -1",
  "userId": -1,
  "itemId": 1
}
```

**Solution:** Ensure the userId exists in the database

### Error 2: Book Not Found

**Request:**

```bash
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": -1}'
```

**Response (400):**

```json
{
  "status": "error",
  "message": "Book not found with ID: -1",
  "userId": 1,
  "itemId": -1
}
```

**Solution:** Ensure the itemId exists in the database

### Error 3: Book Not Available

**Request (after checkout):**

```bash
# First checkout
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'

# Second attempt to checkout same book
curl -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 2, "itemId": 1}'
```

**Response (400):**

```json
{
  "status": "error",
  "message": "Book is not available for checkout",
  "userId": 2,
  "itemId": 1
}
```

**Solution:** Book must be returned before another user can check it out

### Error 4: Book Not Checked Out by User

**Request:**

```bash
curl -X POST http://localhost:8080/api/return \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 999}'
```

**Response (400):**

```json
{
  "status": "error",
  "message": "User has not checked out this book",
  "userId": 1,
  "itemId": 999
}
```

**Solution:** Ensure the user has actually checked out the book before attempting return

## Database Management

### Access H2 Console

1. Navigate to: `http://localhost:8080/h2-console`
2. Use credentials:
    - JDBC URL: `jdbc:h2:mem:testdb`
    - Username: `sa`
    - Password: (leave blank)

### Useful SQL Queries

**View all books:**

```sql
SELECT *
FROM books;
```

**View all users:**

```sql
SELECT *
FROM users;
```

**View checked-out books for a user:**

```sql
SELECT b.*
FROM books b
         JOIN user_items ub ON b.item_id = ub.item_id
WHERE ub.user_id = 1;
```

**View available books:**

```sql
SELECT ci.item_id,
       ci.title,
       ci.available,
       b.author
FROM circulation_items ci
         JOIN books b ON b.item_id = ci.item_id
WHERE ci.available = true;
```

**View unavailable books:**

```sql
SELECT ci.item_id,
       ci.title,
       ci.available,
       b.author
FROM circulation_items ci
         JOIN books b ON b.item_id = ci.item_id
WHERE ci.available = false;
```

## Response Codes Reference

| Code | Meaning      | Common Cause                                             |
|------|--------------|----------------------------------------------------------|
| 200  | OK           | Request successful                                       |
| 400  | Bad Request  | Validation error (user/book not found, book unavailable) |
| 500  | Server Error | Unexpected server issue                                  |

## Testing Checklist

- [ ] Checkout available book - should succeed
- [ ] Checkout already checked out book - should fail
- [ ] Return checked out book - should succeed
- [ ] Return book never checked out - should fail
- [ ] Multiple users can each checkout their own books
- [ ] User can checkout multiple books
- [ ] Verify book becomes available after return

## Performance Tips

1. **Batch Operations:** For bulk checkouts, consider sending multiple requests
2. **Error Handling:** Always check response status before proceeding
3. **Connection Pooling:** HikariCP is already configured for optimal performance
4. **Caching:** For high-traffic scenarios, consider implementing Redis

## Debugging

### Enable SQL Logging

Edit `application.properties`:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Check Application Logs

```bash
./mvnw spring-boot:run | grep -i "error\|exception"
```

### Test with Detailed Output

```bash
curl -v -X POST http://localhost:8080/api/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "itemId": 1}'
```

The `-v` flag shows request/response headers and timing.

## Common Issues & Solutions

| Issue              | Solution                                     |
|--------------------|----------------------------------------------|
| Connection refused | Ensure app is running on port 8080           |
| 404 Not Found      | Check endpoint URL spelling (case-sensitive) |
| 400 Bad Request    | Verify JSON format and required fields       |
| Database locked    | H2 in-memory DB is fresh each startup        |

## Next Steps

1. Add authentication for users
2. Implement book search endpoints
3. Add due date tracking for checkouts
4. Implement fine calculations
5. Add notification system for overdue books
6. Create admin endpoints for book management

---

**Version:** 1.0  
**Last Updated:** August 2026
