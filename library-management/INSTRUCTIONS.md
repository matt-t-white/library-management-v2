Instructions:

Activity Overview:
The activity assesses your fundamental understanding of Java, object-oriented programming, basic data structures, and ability to implement and test a simple feature. The focus will be on implementing a basic feature for a library management system.

Tech Stack:
• Programming Language: Java
• Framework: Spring Boot (for creating RESTful APIs)
• Database: H2 (in-memory database for simplicity)
• Build Tool: Maven or Gradle
• Testing Framework: JUnit 5

Scenario:
You are part of a development team building a library management system. One of the key features to be implemented is a "Book Checkout and Return" system. The goal is to design and develop a simple module that allows users to check out and return books.

Requirements:
1. Input Data:
   o A list of books with details (book ID, title, author, availability status).
   o A list of users with details (user ID, name, list of currently checked-out books).
2. Functional Requirements:
   o Implement a REST API endpoint to check out a book for a user.
   o Implement a REST API endpoint to return a book for a user.
   o Ensure that a book cannot be checked out if it is already checked out.
   o Maintain a record of books currently checked out by each user.
3. Non-Functional Requirements:
   o Ensure the code is modular, maintainable, and well-documented.
   o Write unit tests to ensure the correctness of the methods.

Steps:
1. Design:
   o Classes and Methods: Define the necessary classes (e.g., Book, User, LibraryService) and their methods.
   o Data Structures: Choose appropriate data structures to store books and users.
2. Implementation:
   o Book Class: Implement the Book class with attributes like bookID, title, author, and isAvailable.
   o User Class: Implement the User class with attributes like userID, name, and a list of checked-out books.
   o LibraryService Class: Implement the LibraryService class with methods to check out and return books.
   § checkoutItem(userID, bookID): Checks out a book for the user if it is available.
   § returnBook(userID, bookID): Returns a book to the library and updates the user's record.
   o Controllers: Implement REST controllers to expose the checkoutItem and returnBook methods as endpoints.
   o Repository Layer: Use Spring Data JPA to interact with the H2 database for storing and retrieving books and user data.
3. Testing:
   o Write unit tests using JUnit 5 to ensure the correctness of the checkout and return methods.
   o Test cases should cover scenarios such as checking out an available book, returning a checked-out book, and handling cases where a book is already checked out.
4. Documentation:
   o Document the classes and methods, explaining their purpose and usage.
   o Provide a README file with instructions on how to set up and run the module.

Evaluation Criteria:
1. Technical Proficiency:
   o Understanding of Java and object-oriented programming principles.
   o Ability to design and implement classes and methods based on requirements.
   o Familiarity with Spring Boot and RESTful API design.
2. Problem-Solving Skills:
   o Approach to designing the system and handling edge cases.
   o Ability to choose appropriate data structures for the task.
3. Code Quality:
   o Code readability, modularity, and adherence to best practices.
   o Effectiveness of testing and documentation.
4. Communication:
   o Ability to explain design decisions and trade-offs.
   o Clarity in documenting the system and providing instructions.

The use of AI tools is expected and encouraged. Time can be allocated for design, coding, testing, and documentation. Please let us know if you need access to necessary tools and resources, such as a development environment and relevant libraries.

You are expected to submit your code via a Code Repository link (recommended) 2 days prior to your scheduled final interview.