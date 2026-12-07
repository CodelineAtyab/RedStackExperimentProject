# Issue #860 – JPA Queries, OOP and SQL DML

## 1. Custom JPA Queries

I practised creating custom JPQL queries using Spring Data JPA's `@Query` annotation.

Unlike SQL, JPQL works with entity classes and their properties.

Examples from my project:

**FeedbackRepository**

```java
@Query("SELECT f FROM Feedback f WHERE f.type = :type")
List<Feedback> findByType(@Param("type") FeedbackType type);

@Query("SELECT f FROM Feedback f WHERE f.byCustomer.name = :name")
List<Feedback> findByCustomerName(@Param("name") String name);
```

**CustomerRepository**

```java
@Query("SELECT c FROM Customer c WHERE c.name LIKE %:text%")
List<Customer> searchByName(@Param("text") String text);
```

### JPQL and generated SQL

JPQL example:

```sql
SELECT f FROM Feedback f WHERE f.type = :type
```

Hibernate translates JPQL into SQL that the database can execute.

**Generated SQL from Hibernate:**

[Paste the corresponding SQL statement from your application console here.]

## 2. Logging with Logback and SLF4J

I configured `logback-spring.xml` to log messages to:

- The application console.
- A rolling log file at `logs/desk-api.log`.

The rolling file is configured with a size limit of 10 MB and a maximum of 7 archived files.

I also used SLF4J loggers in my controllers instead of `System.out.println()`.

The log statements use `{}` placeholders and include `info` and `warn` levels.

## 3. Abstract Classes vs Interfaces

I created a separate Maven project named `oop-customer-employee`.

I practised:

- Creating an abstract class called `Person`.
- Extending the abstract class using `Customer` and `Employee`.
- Creating interfaces such as `Payable`, `Notifiable`, and `Reportable`.
- Implementing multiple interfaces in a class.
- Using polymorphism with a common parent class.
- Extending an interface using another interface (`ManagerDuties extends Reportable`).

### What I learned

An abstract class allows related classes to share common fields and methods.

An interface defines a contract that different classes can implement without requiring them to share the same parent class.

Java allows a class to extend only one class, but it can implement multiple interfaces.

## 4. SQL DML Operations in DbVisualizer

I practised SQL DML operations against the `CUSTOMER` table using DbVisualizer.

The operations included:

- `INSERT` – adding a new customer record.
- `SELECT` – retrieving records.
- `UPDATE` – modifying an existing customer record.
- `DELETE` – removing a customer record.

Screenshots showing the operations are included in this project.

## 5. Challenges and Learning

I practised the difference between JPQL and SQL, how Hibernate translates JPQL into SQL, how to configure application logging, and how abstract classes differ from interfaces.

I also practised modifying database records directly using SQL DML statements.