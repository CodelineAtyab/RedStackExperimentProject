# Issue #832 – Swagger UI and Oracle JPA Persistence

## Part 1 – Swagger UI and Postman

Swagger UI allows developers to view and test API endpoints without manually creating requests.

OpenAPI is a standard used to describe APIs, including their endpoints, request bodies, responses and authentication requirements.

In this task, I:

- Configured Swagger UI in my Spring Boot application.
- Allowed access to Swagger through SecurityConfig.
- Imported the OpenAPI specification into Postman.
- Tested the customer and feedback endpoints.

Swagger UI: `http://localhost:8080/docs`

OpenAPI: `http://localhost:8080/v3/api-docs`

## Part 2 – Oracle Database and JPA

Previously, I used ArrayLists to store customers and feedback. The problem was that all the data was lost when the application stopped.

In this task, I replaced the ArrayLists with an Oracle database to make the data persistent.

I used Docker to run Oracle and DBVisualizer to view the database tables and execute SQL queries.

## Reading and Learning

### Concurrency

Concurrency is when multiple tasks or requests are being processed during overlapping periods of time.

For example, multiple users can send requests to a Spring Boot application at the same time.

### Race Condition

A race condition happens when multiple threads access or modify shared data at the same time, causing unexpected results.

For example, two requests accessing the same ID counter could generate duplicate IDs.

### Synchronized

The `synchronized` keyword allows only one thread at a time to access a section of code protected by the same lock. It helps prevent race conditions.

### ACID Properties

- **Atomicity:** All operations in a transaction succeed or none of them are applied.
- **Consistency:** Data must follow the database rules.
- **Isolation:** Transactions should not incorrectly interfere with each other.
- **Durability:** Committed data remains saved.

### JPA and Hibernate

JPA is a standard that defines how Java objects are mapped to database tables.

Hibernate is an implementation of JPA that handles the mapping and generates SQL queries.

Spring Data JPA provides repositories and ready-made methods to make database operations easier.

### DDL and DML

DDL (Data Definition Language) is used to manage the structure of the database.

Examples: CREATE, ALTER and DROP.

DML (Data Manipulation Language) is used to modify the data inside the database.

Examples: INSERT, UPDATE and DELETE.

## Implementation

### Dependencies

I added two Maven dependencies:

- `spring-boot-starter-data-jpa`
- `ojdbc11`

### Entities

I converted Customer and Feedback into JPA entities.

The annotations I used were:

| Annotation | Purpose |
|---|---|
| `@Entity` | Represents a database entity. |
| `@Id` | Defines the primary key. |
| `@GeneratedValue` | Generates IDs automatically. |
| `@Column` | Configures a column. |
| `@ManyToOne` | Links multiple feedback records to one customer. |
| `@JoinColumn` | Defines the foreign key column. |
| `@Enumerated` | Defines how enums are stored. |

I replaced manual ID generation with UUIDs using `GenerationType.UUID`.

I also used `EnumType.STRING` to store feedback types as strings.

### Customer and Feedback Relationship

I used `@ManyToOne` to link feedback to customers.

One customer can have multiple feedback records.

The Feedback entity now contains a Customer object instead of storing the customer's name and ID separately.

### Repositories and Services

I created CustomerRepository and FeedbackRepository, which extend JpaRepository.

I injected the repositories into the services using `@Autowired` and replaced the ArrayList operations with repository methods.

| Previous | Now |
|---|---|
| `add()` | `save()` |
| `stream().filter()` | `findById()` |
| Return ArrayList | `findAll()` |
| `remove()` | `deleteById()` |
| `clear()` | `deleteAll()` |

I also used `@PostConstruct` to generate dummy customers and feedback when the database tables are empty.

### Controllers

I updated the controllers to work with the new entities and services while keeping the existing DTOs and role-based access control.

## Database Persistence Testing

### ddl-auto=create

I created a customer called TEST using Postman and verified that it was stored in Oracle using DBVisualizer.

After restarting the application, the TEST customer disappeared because Hibernate recreated the tables.

### ddl-auto=update

I changed the configuration to `update` and created another customer.

After restarting the application, the customer was still available in the database.

This confirmed that the data was preserved.

| Configuration | Result after restart |
|---|---|
| `create` | Data was lost. |
| `update` | Data was preserved. |

I kept `ddl-auto=update` in my final configuration.

## Testing

I updated the service unit tests using Mockito because the services now depend on repositories.

All 23 tests passed successfully.

- CustomerServiceTest: 12 tests
- FeedbackServiceTest: 10 tests
- Application context: 1 test

I also tested the API endpoints and verified the stored data using Postman, Swagger UI and DBVisualizer.

I verified the Customer and Feedback relationship using an SQL JOIN.

## Problems Faced and Solutions

| Problem | Solution |
|---|---|
| Postman could not import OpenAPI. | Corrected the OpenAPI configuration and added the required API information. |
| Oracle connection error ORA-12514. | Changed the service name from ORCL to FREEPDB1. |
| Duplicate JPA dependency in pom.xml. | Removed the duplicate dependency. |
| Cannot find symbol errors. | Updated the models and simplified the repository methods. |
| Application context test failed. | Started Docker Desktop and the Oracle container, then reran the tests. |
| Profile returned 401 Unauthorized. | Used the correct customer username and credentials. |

## What I Learned

- How to document and test APIs using Swagger and Postman.
- How to connect Spring Boot to Oracle.
- How JPA, Hibernate and repositories work together.
- How to create entities and database relationships.
- How to replace ArrayLists with persistent database storage.
- How to generate UUIDs automatically.
- The difference between `ddl-auto=create` and `ddl-auto=update`.
- How to test services using Mockito.

## Conclusion

I successfully replaced the ArrayList storage with Oracle using JPA and Hibernate. The application can now store and retrieve customers and feedback from the database, and the data remains saved after restarting the application with `ddl-auto=update`.


# Issue #860 – JPA Queries, OOP and DML

## Part 1 – Custom JPA Queries and Logback

### JPQL

JPQL is used to query Java entities and their fields instead of database tables and columns.

I used `@Query` to create custom repository methods and `@Param` to pass values into the queries.

I implemented the following endpoints:

| Endpoint | Purpose |
|---|---|
| `/feedbacks/comments` | Get all feedback comments. |
| `/feedbacks/type/{type}` | Filter feedback by type. |
| `/feedbacks/customer?name=Sara` | Get feedback by customer name. |
| `/customers/search?text=ar` | Search customers by partial name. |

### Hibernate SQL

I enabled `spring.jpa.show-sql=true` to view the SQL generated by Hibernate.

JPQL query:

```sql
select f from Feedback f where f.type = :type
```

Generated SQL:

```sql
select f1_0.id,f1_0.customer_id,f1_0.feedback_comment,f1_0.feedback_type
from feedback f1_0
where f1_0.feedback_type=?
```

I learned that Hibernate converts JPQL into SQL and binds the parameter values separately.

### Logback

I created `logback-spring.xml` to configure console and file logging.

- Logs are saved in `logs/feedback.log`.
- The rolling file size is configured to 10 MB.
- A maximum of seven files is configured, including the active file.
- I used SLF4J with `{}` placeholders.
- I added INFO and WARN messages.
- I updated `.gitignore` to exclude generated log files.

### Logging Results

```text
INFO - Found 1 feedbacks of type SUGGESTION
INFO - Customer feedback search returned 2 results
INFO - Customer search returned 0 results
WARN - No customers found for the search
```

### Testing

All new endpoints were tested successfully using Postman.

All 23 automated tests passed with no failures or errors.

### Problems Faced and Solutions

| Problem | Solution |
|---|---|
| Uncommitted changes were mixed between branches. | Used Git stash to save and recover the changes. |
| Merge conflict in CustomerController. | Resolved the conflict and kept the correct branch version. |
| Incorrect join column name. | Changed it back to `customer_id`. |

### What I Learned

- How to write custom JPQL queries.
- How to use named parameters.
- How to search using LIKE.
- How Hibernate generates SQL.
- How to configure Logback and use different logging levels.