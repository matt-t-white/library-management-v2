-- Seed large sample dataset: 100 users, 10,000 books, and a few sample checkouts
-- Uses H2's SYSTEM_RANGE to efficiently generate rows instead of listing thousands of literals.

-- Create 100 users: User 1 .. User 100
INSERT INTO users (name)
SELECT 'User ' || X
FROM SYSTEM_RANGE(1, 100) AS R(X);


-- Create 10,000 circulation items first.
-- Every 1000th item is marked unavailable to simulate checked-out items.
INSERT INTO circulation_items (title, available)
SELECT
    'Book ' || X,
    CASE
        WHEN MOD(X, 1000) = 0 THEN FALSE
        ELSE TRUE
        END
FROM SYSTEM_RANGE(1, 10000) AS R(X);


-- Create the corresponding Book records.
-- The generated IDs from circulation_items are 1..10000,
-- so each Book points to the matching circulation_items.item_id.
INSERT INTO books (item_id, author)
SELECT
    X,
    'Author ' || X
FROM SYSTEM_RANGE(1, 10000) AS R(X);


-- Add a few sample checkouts linking users to circulation items.
-- These items correspond to Book 1000, Book 2000, etc.
INSERT INTO user_items (user_id, item_id) VALUES
                                                     (1, 1000),
                                                     (2, 2000),
                                                     (3, 3000),
                                                     (4, 4000),
                                                     (5, 5000);