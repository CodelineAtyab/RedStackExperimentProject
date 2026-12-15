Closes #860

This PR implements all three parts of the task: custom JPA queries + Logback (Part 1),
abstract class vs. interface OOP practice (Part 2), and DML SQL practice in DB Visualizer
(Part 3).

---

# 🟦 Part 1 — Custom JPA queries with `@Query` + Logback

## What was added

**`FeedbackRepository`** — two `@Query` methods:
```java
@Query("SELECT f FROM Feedback f WHERE f.type = :type")
List<Feedback> findByType(@Param("type") FeedbackType type);

@Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
List<Feedback> findByCustomerName(@Param("name") String name);
```

**`CustomerRepository`** — one `@Query` method using `LIKE`:
```java
@Query("SELECT c FROM Customer c WHERE c.name LIKE %:text%")
List<Customer> searchByName(@Param("text") String text);
```

**New endpoints:**
- `GET /feedback/type/{type}`
- `GET /feedback/customer?name=...`
- `GET /customers/search?text=...`

**Logging:** both controllers now use an SLF4J logger with `{}` placeholders (`info` on
every call, `warn` when a result set is empty) instead of `System.out.println`.

**`logback-spring.xml`** added under `src/main/resources`, logging to the console and to
a size-based rolling file (`logs/desk-api.log`, 10MB per file, 7 kept).

> Note: the task text calls the feedback text field "comment," but our entity field is
> `message` (`feedback_message` in the DB) — the queries and endpoints below use `message`
> throughout for consistency with the existing codebase.

## JPQL vs generated SQL

**JPQL (what I wrote — refers to the `Feedback` class and its `type` field):**
```java
@Query("SELECT f FROM Feedback f WHERE f.type = :type")
```

**SQL (what Hibernate generated — refers to the real table/column names):**
```sql
select
  f1_0.id,
  f1_0.customer_id,
  f1_0.feedback_message,
  f1_0.type
from
  feedback f1_0
where
  f1_0.type=?
```

My JPQL talks about the `Feedback` entity and its `type` field. Hibernate translates that
into SQL using the real table name `feedback` and column names like `feedback_message`,
based on the mapping defined by the entity's `@Column`/`@Table` annotations.

## Log output (console + `logs/desk-api.log`)

```
2026-12-07 11:16:09 [http-nio-127.0.0.1-8080-exec-1] INFO  o.e.controllers.FeedbackController - GET /feedback/customer?name=Salma - returned 0 feedbacks
2026-12-07 11:16:09 [http-nio-127.0.0.1-8080-exec-1] WARN  o.e.controllers.FeedbackController - GET /feedback/customer?name=Salma - no feedback found for that name
2026-12-07 11:29:31 [http-nio-127.0.0.1-8080-exec-10] INFO  o.e.controllers.FeedbackController - GET /feedback/type/PRAISE - returned 1 feedbacks
2026-12-07 11:32:46 [http-nio-127.0.0.1-8080-exec-5] INFO  o.e.controllers.FeedbackController - GET /feedback/customer?name=Yahya - returned 2 feedbacks
2026-12-07 11:33:41 [http-nio-127.0.0.1-8080-exec-10] INFO  o.e.controllers.CustomerController - GET /customers/search?text=Essam - returned 1 customers
```

## Part 1 checklist

- [x] `FeedbackRepository` has two `@Query` methods (by type, by customer name)
- [x] `CustomerRepository` has one `@Query` method using `LIKE`
- [x] Every query uses a named parameter (`:type`, `:name`, `:text` + `@Param`)
- [x] Each query has a working `GET` endpoint, tested in Postman
- [x] JPQL query shown next to its generated SQL (above)
- [x] `logback-spring.xml` exists, logs to console and a size-based rolling file
- [x] Controllers use an SLF4J logger with `{}` placeholders, no `System.out.println`
- [x] At least one `info` and one `warn` log (above)
- [x] Log file lines included (above)

---

# 🟩 Part 2 — Abstract class vs. interface (`experiments_area/from_<you>/oop-customer-employee/`)

New plain Maven project (Java 17, no Spring Boot dependencies).

## Design

- `Person` — **abstract**: holds `id`/`name`, a constructor, a finished `introduce()`
  method, and one `abstract` method `getRole()`. Nobody in the system is "just a person,"
  so it can never be instantiated directly.
- `Payable`, `Notifiable`, `Reportable` — ability interfaces (no fields, no constructor,
  abstract methods by default).
- `ManagerDuties extends Reportable` — an interface extending another interface, adding
  `approveLeave(...)`.
- `Customer extends Person implements Notifiable`
- `Employee extends Person implements Payable, Notifiable, Reportable` — one parent
  class, three interfaces
- `Manager extends Employee implements ManagerDuties`
- `Main` — builds one of each, exercises `List<Person>`, `List<Payable>`, and
  `List<Notifiable>`, and calls `approveLeave`.

## Verified output

Ran `Main` and confirmed the output is an exact match with the expected output:
```
Hi, I am Salma
role: Customer
Hi, I am Khalid
role: Employee
Hi, I am Aisha
role: Manager
Khalid monthly pay: 650.0
Aisha monthly pay: 1200.0
[to Salma] Shop closes early today
[to Khalid] Shop closes early today
[to Aisha] Shop closes early today
Leave approved for Khalid by Aisha
```

## Abstract class vs. interface

An **abstract class** says what something **is**. `Person` is abstract because nobody in
this system is "just a person" — every object is a `Customer`, `Employee`, or `Manager`.
It can hold normal fields and a constructor, and mix finished methods with unfinished
`abstract` ones — but a class can `extend` only **one** of them.

An **interface** says what something **can do**. `Payable`, `Notifiable`, and `Reportable`
are abilities, not identities — no fields (only constants), no constructor, every method
abstract by default. A class can `implement` **many** interfaces at once, because an
interface only promises *what* exists, never *how* — so there's nothing for the compiler
to get confused about when a class promises several abilities simultaneously.

## `extends` vs `implements`

- class → class: `class Employee extends Person`
- class → interface: `class Employee implements Payable`
- interface → interface: `interface ManagerDuties extends Reportable` (an interface
  **extends** another interface — it never `implements` one)
- all together: `class Employee extends Person implements Payable, Notifiable, Reportable`

## Interface extending interface

`ManagerDuties extends Reportable` adds one more method (`approveLeave`) on top of
everything `Reportable` already requires. Any class implementing `ManagerDuties` must
provide both `writeReport()` (inherited) and `approveLeave(...)` (its own addition).

## Why only one parent class?

If `Employee` could extend two classes that both defined a method like `getName()` with
different implementations, Java would have no rule for which one to run (the "diamond
problem"). Interfaces sidestep this because they only declare *what* a method signature
looks like, not an implementation, so implementing many of them is always safe.

## The two "break it" experiments

**`new Person("x1", "Test");`**
```
error: Person is abstract; cannot be instantiated
```
Java won't let you instantiate an abstract class directly — only a concrete subclass that
fills in every `abstract` method.

**`class BadEmployee extends Person, Customer { ... }`**
```
error: '{' expected
```
This is a syntax error, not a semantic one — Java's `extends` clause for a class only
ever accepts one type, so the compiler rejects the comma before it even gets to checking
for method conflicts.

## Why can a `Customer` go into `List<Notifiable>` but not `List<Payable>`?

`Customer extends Person implements Notifiable` — it only declared the `Notifiable`
ability, not `Payable`. A `List<Payable>` can only hold objects whose class declares
`implements Payable`, and `Customer` never did, so the compiler rejects adding it to that
list.

## Part 2 checklist

- [x] Plain Maven project, no Spring Boot, `mvn clean test-compile` passes
- [x] `Person` is `abstract`, with fields, a constructor, one finished and one abstract method
- [x] `Payable`, `Notifiable`, `Reportable` interfaces exist; `ManagerDuties extends Reportable`
- [x] `Employee` extends one class and implements three interfaces
- [x] `Main` uses `List<Person>`, `List<Payable>`, `List<Notifiable>` as described
- [x] Explanations above cover abstract vs interface, `extends` vs `implements`, interface
  extending interface, one-parent-class rule, and the two errors from step 6

---

# 🟥 Part 3 — DML in DB Visualizer

Connected DB Visualizer to the project's Oracle DB (`localhost:1521`, service `FREEPDB1`,
user `desk`) and ran DML against `CUSTOMERS` and `FEEDBACK` (full script saved as
`dml-practice.sql`).

## DML vs DDL

**DDL (Data Definition Language)** changes the database's *structure* — `CREATE`,
`ALTER`, `DROP`, `TRUNCATE`. Hibernate already handles this for us via `ddl-auto`, which
generated `CUSTOMERS` and `FEEDBACK` from our `@Entity` classes. No DDL was run in this
part.

Example (not run):
```sql
CREATE TABLE customer (
    id   VARCHAR2(255) PRIMARY KEY,
    name VARCHAR2(255)
);
```

**DML (Data Manipulation Language)** changes the *data* inside existing tables —
`INSERT`, `SELECT`, `UPDATE`, `DELETE`. This is what Part 3 practices.

Example (run as part of this task):
```sql
INSERT INTO customers (id, name) VALUES ('cust-101', 'Noor Al Balushi');
```

## What was run

- **Create:** 2 `INSERT`s into `CUSTOMERS`, 3 into `FEEDBACK` (linked via `customer_id`)
- **Read:** all customers; all feedback of type `SUGGESTION`; feedback joined with
  customer name; feedback count per type (`COUNT(*)` + `GROUP BY type`)
- **Update:** one feedback's comment, one customer's name
- **Delete:** one feedback row, by id
- `COMMIT;` to persist the transaction

Every `UPDATE`/`DELETE` includes a `WHERE` targeting a specific row by id.

## Verifying the DB and the API agree

After running the script, I called the Part 1 endpoints again and confirmed the SQL
changes are visible through the application itself: `GET /customers/search?text=Noor`
returned the customer with its SQL-updated name (`"Noor Al Balushi-Said"`), confirming
both DB Visualizer and the running app read from the same data.

## Part 3 checklist

- [x] DB Visualizer connected to the Oracle DB
- [x] 2 `INSERT`s into `CUSTOMER`, 3 into `FEEDBACK`, 4 `SELECT`s (join + group-by
  included), 2 `UPDATE`s, 1 `DELETE`
- [x] Every `UPDATE`/`DELETE` has a `WHERE`
- [x] No DDL run
- [x] SQL-inserted rows appear in the Part 1 API endpoint
- [x] DML vs DDL explained above, with one example of each

---

## Submission checklist

- [x] Branch name follows the README pattern
- [x] Part 1 changes are in the desk-api project; Part 2 is a new folder
  `experiments_area/from_isam_ali/oop-customer-employee/`
- [x] Part 3 SQL saved as `experiments_area/from_isam_ali/oop-customer-employee/dml-practice.sql`
- [x] Both Maven projects build without errors
- [x] Syntax written by hand (Logback config is the one AI-assisted exception, per the
  task's own rule)