-- Seed large sample dataset: 100 users, 10,000 books, and a few sample checkouts
-- Uses H2's SYSTEM_RANGE to efficiently generate rows instead of listing thousands of literals.

-- Create 100 users: User 1 .. User 100
INSERT INTO users (name)
SELECT 'User ' || X FROM SYSTEM_RANGE(1,100) AS R(X);

-- Create 10,000 books: Book 1 .. Book 10000
-- Mark every 1000th book as unavailable to simulate checked-out items
INSERT INTO books (title, author, is_available)
SELECT 'Book ' || X, 'Author ' || X,
       CASE WHEN MOD(X,1000)=0 THEN FALSE ELSE TRUE END
FROM SYSTEM_RANGE(1,10000) AS R(X);

-- Add a few sample checkouts linking users to some of the unavailable books
-- (user_id, book_id)
INSERT INTO user_books (user_id, book_id) VALUES
  (1, 1000),
  (2, 2000),
  (3, 3000),
  (4, 4000),
  (5, 5000);

-- Verification notes:
-- After application startup, run:
--   SELECT COUNT(*) FROM users;      -- should return 100
--   SELECT COUNT(*) FROM books;      -- should return 10000
--   SELECT COUNT(*) FROM user_books; -- should return 5 (from above)

-- This file is designed for the in-memory H2 DB (jdbc:h2:mem:testdb). Ensure
-- spring.sql.init.mode=always and spring.jpa.defer-datasource-initialization=true
-- are set in application.properties so schema is created before data scripts run.
