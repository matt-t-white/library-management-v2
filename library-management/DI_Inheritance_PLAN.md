# Library Management System - Scalability Architecture Plan

## Problem Statement
The current system is tightly coupled to Books only. To scale and support multiple circulation item types (DVDs, audiobooks, etc.) with varying checkout durations and due date tracking, we need:
1. A polymorphic base class for all circulation items
2. Configurable checkout duration strategies via dependency injection
3. Due date tracking in the `user_books` junction table
4. Support for heterogeneous item types checking out to users

## Proposed Approach

### Core Changes

1. **Create CirculationItem Abstract Base Class**
    - Move common fields from Book to CirculationItem (title, author/creator, isAvailable, itemId)
    - Use JPA single table inheritance or joined table inheritance
    - Each subclass (Book, DVD, AudioBook) defines specific properties

2. **Implement CheckoutPolicy Strategy Pattern**
    - Create `CheckoutPolicy` interface with configurable checkout duration
    - Implement concrete policies: `StandardCheckoutPolicy` (14 days), `PopularItemPolicy` (7 days), `LongTermPolicy` (28 days)
    - Items declare their checkout policy via an enum or field
    - Spring dependency injection manages policy selection

3. **Enhance user_books Junction Table**
    - Add `dueDate` column (timestamp)
    - Add `checkoutDate` column (timestamp)
    - Add `itemType` column for tracking item type (BOOK, DVD, AUDIOBOOK)
    - Consider adding a join entity: `Checkout` with full lifecycle tracking

4. **Refactor Service Layer**
    - Update `LibraryService.checkoutItem()` to accept CirculationItem and calculate due dates
    - Inject CheckoutPolicy resolver that determines policy based on item type/attributes
    - Support generic checkout/return for any item type
    - Add overdue tracking/querying capabilities

5. **Database Migrations**
    - Add columns to `user_books` (or create new `checkouts` table)
    - Update `books` table or create unified `circulation_items` table
    - Create `checkout_policies` lookup table if using configuration-driven policies

### Benefits
- **Scalability**: Adding DVD, magazine, or other item types requires minimal changes
- **Flexibility**: Checkout durations easily configurable per item type or individual item
- **Maintainability**: Clear separation of concerns with strategy pattern
- **Extensibility**: Easy to add new policies or item types without modifying existing code

## Implementation Todos
1. Create CirculationItem base class
2. Refactor Book to extend CirculationItem
3. Create DVD and AudioBook entities
4. Design CheckoutPolicy interface and implementations
5. Update database schema and migrations
6. Create Checkout join entity for tracking due dates
7. Refactor LibraryService checkout/return logic
8. Update repositories and queries
9. Update DTOs and API contracts
10. Update tests to cover multiple item types and policies
11. Documentation updates

## Database Schema Evolution
```
Current: books (bookId, title, author, isAvailable)
         users (userId, name)
         user_books (user_id, book_id)

Target: circulation_items (itemId, itemType, title, creator, isAvailable, checkoutPolicyType)
        books (bookId, ...) -- extends via inheritance
        dvds (dvdId, ...) -- extends via inheritance
        users (userId, name)
        checkouts (checkoutId, userId, itemId, checkoutDate, dueDate, returnDate, itemType)
```

## Notes
- Consider whether to migrate to a dedicated `Checkout` entity vs. adding columns to `user_books`
- A dedicated entity provides better audit trail and lifecycle tracking
- May need to index on dueDate for overdue report queries
- Backward compatibility: Plan data migration strategy for existing checkouts
