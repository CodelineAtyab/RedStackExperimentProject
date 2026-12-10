# Issue #832 – Swagger UI and Oracle JPA Persistence

## Part 1 – Swagger UI and Postman

Swagger UI allows developers to view and test API endpoints. OpenAPI is a standard that describes endpoints, requests, responses and authentication.

- Configured Swagger UI and allowed access through SecurityConfig.
- Imported the OpenAPI specification into Postman and tested the customer and feedback endpoints.
- Swagger UI: `http://localhost:8080/docs`
- OpenAPI: `http://localhost:8080/v3/api-docs`

## Part 2 – Oracle Database and JPA

I replaced ArrayLists with Oracle so that customer and feedback data remains saved after restarting the application. I used Docker to run Oracle and DBVisualizer to view the database.

### Reading and Learning

- **Concurrency:** Multiple tasks or requests are processed during overlapping periods of time.
- **Race condition:** Threads access shared data in a way that can cause unexpected results, such as duplicate IDs.
- **Synchronized:** Allows one thread at a time to access code protected by the same lock.
- **JPA:** A standard for mapping Java objects to database tables.
- **Hibernate:** An implementation of JPA that handles object mapping and generates SQL.
- **Spring Data JPA:** Provides repositories and ready-made database methods.
- **DDL:** Changes the database structure, for example `CREATE TABLE`, `ALTER` and `DROP`.
- **DML:** Works with data inside tables, for example `INSERT`, `UPDATE` and `DELETE`.

### ACID Properties

- **Atomicity:** All operations in a transaction succeed or none are applied.
- **Consistency:** Data follows the database rules.
- **Isolation:** Transactions do not incorrectly interfere with each other.
- **Durability:** Committed data remains saved.

### Implementation

I added `spring-boot-starter-data-jpa` and `ojdbc11` to the Maven project and converted Customer and Feedback into JPA entities.

| Annotation | Purpose |
|---|---|
| `@Entity` | Represents a database entity. |
| `@Id` | Defines the primary key. |
| `@GeneratedValue` | Generates IDs automatically. |
| `@Column` | Configures a column. |
| `@ManyToOne` | Links many feedback records to one customer. |
| `@JoinColumn` | Defines the foreign key column. |
| `@Enumerated` | Defines how enums are stored. |

I used `GenerationType.UUID` for IDs, `EnumType.STRING` for feedback types and `customer_id` to link feedback to customers.

I created CustomerRepository and FeedbackRepository using JpaRepository and injected them into the services with `@Autowired`.

| ArrayList operation | Repository method |
|---|---|
| `add()` | `save()` |
| `stream().filter()` | `findById()` |
| Return list | `findAll()` |
| `remove()` | `deleteById()` |
| `clear()` | `deleteAll()` |

I used `@PostConstruct` to generate dummy data when the tables are empty. I updated the controllers while keeping the existing DTOs and role-based access control.

After receiving review comments, I replaced the customer deletion try/catch blocks with simple checks for customer existence and related feedback. The existing Mockito tests were kept unchanged.

### Persistence Testing

| Configuration | Result after restart |
|---|---|
| `ddl-auto=create` | The TEST customer disappeared because the tables were recreated. |
| `ddl-auto=update` | The customer remained saved. |

I kept `ddl-auto=update` in the final configuration.

### Testing

I tested the endpoints using Swagger UI and Postman and verified the data and customer relationship in DBVisualizer.

All 23 automated tests passed: 12 CustomerService tests, 10 FeedbackService tests and one application context test. Mockito was used to mock repository dependencies.

### Problems Faced and Solutions

| Problem | Solution |
|---|---|
| Postman could not import OpenAPI. | Corrected the OpenAPI configuration. |
| Oracle connection error ORA-12514. | Changed the service name from ORCL to FREEPDB1. |
| Duplicate JPA dependency. | Removed the duplicate from pom.xml. |
| Cannot find symbol errors. | Updated the models and repository methods. |
| Application context test failed. | Started Docker and Oracle, then reran the tests. |
| Profile returned 401 Unauthorized. | Used the correct customer credentials. |

---

# Issue #860 – JPA Queries, OOP and DML

## Part 1 – Custom JPA Queries and Logback

### JPQL

JPQL queries Java entities and fields instead of database tables and columns. I used `@Query` for custom repository methods and `@Param` for named parameters. I used `LIKE` to search for partial names.

| GET endpoint | Purpose |
|---|---|
| `/feedbacks/comments` | Get all feedback comments. |
| `/feedbacks/type/{type}` | Filter feedback by type. |
| `/feedbacks/customer?name=Sara` | Get feedback by customer name. |
| `/customers/search?text=ar` | Search customers by partial name. |

### Hibernate SQL

I enabled `spring.jpa.show-sql=true` to view the generated SQL.

JPQL:

```sql
select f from Feedback f where f.type = :type
```

Actual Hibernate SQL:

```sql
select f1_0.id,f1_0.customer_id,f1_0.feedback_comment,f1_0.feedback_type
from feedback f1_0
where f1_0.feedback_type=?
```

Hibernate uses the actual table and column names and binds parameter values separately using `?` placeholders.

### Logback

I configured `logback-spring.xml` to log to the console and `logs/feedback.log`. The file rotation is configured at 10 MB with up to seven files, including the active file. I used SLF4J with `{}` placeholders and added INFO and WARN messages. I added generated logs to `.gitignore`.

Actual log messages:

```text
INFO - Found 1 feedbacks of type SUGGESTION
INFO - Customer feedback search returned 2 results
INFO - Customer search returned 0 results
WARN - No customers found for the search
```

I verified console and file logging. Actual file rotation was not tested.

### Testing

All new endpoints worked in Postman, and all 23 automated tests passed without failures or errors.

### Problems Faced and Solutions

| Problem | Solution |
|---|---|
| Changes were mixed between branches. | Used Git stash to save and recover the work. |
| Non-fast-forward push and Git lock errors. | Fetched the remote branch, saved uncommitted changes and rebased before pushing. |
| Merge conflict in CustomerController. | Resolved the conflict and kept the correct branch version. |
| Incorrect join column name. | Changed it back to `customer_id`. |

## Part 2 – Abstract Classes and Interfaces

The implementation and notes for Part 2 are in the separate `oop-customer-employee` Maven project.

## Part 3 – Oracle DML

I connected to Oracle using DBVisualizer and practised DML without changing the database structure.

| Command | What I did |
|---|---|
| `INSERT` | Added two customers and three linked feedback records. |
| `SELECT` | Retrieved all customers and filtered suggestion feedback. |
| `JOIN` | Displayed feedback with customer names using `CUSTOMER_ID`. |
| `COUNT` and `GROUP BY` | Counted feedback records by type. |
| `UPDATE` | Changed one feedback comment and one customer name. |
| `DELETE` | Removed one feedback record by ID. |

I used `WHERE` in UPDATE and DELETE statements to avoid changing unrelated records. DBVisualizer had Auto Commit enabled. I learned that `COMMIT` saves changes when using manual transactions.

Before deletion, the GROUP BY query returned two PRAISE, two SUGGESTION and two COMPLAIN records.

The DML operations were completed successfully. The SQL statements should be saved in `oop-customer-employee/dml-practice.sql`, with Postman evidence showing that the SQL-inserted data is visible through the API.
