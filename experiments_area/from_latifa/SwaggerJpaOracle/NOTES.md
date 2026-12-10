# Task #832 – Swagger, Postman and Oracle with JPA

## Part 1 – Swagger and Postman

- Added the Springdoc dependency.
- Swagger UI is available at `/docs`.
- OpenAPI JSON is available at `/v3/api-docs`.
- Both paths are accessible without login.
- Downloaded openapi.json and imported it into Postman.
- Tested the imported API requests successfully.
- Saved screenshots of the results.

## Part 2 — Oracle Database and JPA

### 1. Concurrency

- **Concurrency:** When multiple requests or tasks are handled during the same period.
- **Race condition:** When multiple threads access or modify the same data, and the result depends on their execution order.
- **Synchronized:** Allows only one thread at a time to execute a protected block of code using the same lock.

### 2. JPA and Hibernate

- **JPA:** A Java specification for working with relational databases using objects.
- **Hibernate:** An implementation of JPA that handles communication between Java entities and the database.

### 3. DDL and DML

- **DDL:** Data Definition Language. Used to create or change the database structure, such as CREATE, ALTER and DROP.
- **DML:** Data Manipulation Language. Used to work with data, such as INSERT, UPDATE, DELETE and SELECT.

### 4. Database Implementation

- Connected Spring Boot to Oracle using Docker.
- Used DbVisualizer to view the database tables.
- Converted Customer and Feedback into JPA entities.
- Used automatically generated UUIDs.
- Linked feedback to customers using `@ManyToOne`.
- Stored FeedbackType as a string using `@Enumerated`.
- Replaced ArrayList storage with JPA repositories.
- Stored customer usernames to maintain the existing profile functionality.

### 5. Persistence Testing

| Configuration | Before restart | After restart |
|---|---|---|
| create | 3 customers, 1 feedback | 2 customers, 0 feedback |
| update | 3 customers, 1 feedback | 3 customers, 1 feedback |

I noticed that `create` recreates the tables and removes the previous data, while `update` keeps the existing records and their UUIDs.

The final configuration is `spring.jpa.hibernate.ddl-auto=update`.

### 6. API Testing

- Imported the updated OpenAPI file into Postman.
- Tested GET customers in Postman successfully.
- Configured HTTP Basic Authentication in Swagger UI.
- Tested GET customers in Swagger UI and the browser.
- Verified that the API returns data stored in Oracle.

### 7. Challenges

Initially, the application could not connect to Oracle because Docker was not running. After starting Docker Desktop, the application connected successfully and the Maven tests passed.

### 8. Additional Changes and Reasons

The following changes were not explicitly required in Task #832:

- **Customer username:** Added the `customer_username` column to link authenticated users to their generated customer UUIDs and keep `/customers/profile` working after restarting. The username is null for customers without login accounts.
- **Default customers:** Used `@PostConstruct` to create the default customers only if they do not already exist, to avoid duplicate records after restarting.
- **OpenApiConfig.java:** Added HTTP Basic Authentication support to Swagger UI so I can authorize users and test protected endpoints.
- **@Transactional:** Used it when deleting a customer and their related feedback to keep the database consistent.
- **DbVisualizer:** Used it to check the database tables, generated UUIDs, customer-feedback relationships and data persistence.
These changes support the existing functionality while moving from ArrayList storage to Oracle.