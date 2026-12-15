# Shop inheritance demo

This is a standalone Maven project using Java 17. Run mvn clean test-compile
and then java -cp target/classes com.abdullah.shop.Main from this folder.

Person owns the id and name and implements introduce once for every subclass.
Its abstract getRole leaves the role choice to each concrete class. An interface
describes a capability a class promises to provide. An Employee extends Person
and implements Payable, Notifiable and Reportable. A Manager extends Employee
and implements ManagerDuties. ManagerDuties extends Reportable, so its contract
includes both writing reports and approving leave. Customers belong in the
notification list because they implement Notifiable. The payroll list accepts
only Payable objects, which includes a Manager through Employee.

Java gives a class one direct superclass. This keeps its inherited class state
and implementation on one chain. Java permits multiple interfaces. If two
unrelated interfaces offer conflicting default implementations, the class
resolves the conflict by overriding the method.

The clean Maven build and the demonstration passed. Two temporary Java sources
outside this project were rejected by javac as expected:

- new Person(...): Person is abstract; cannot be instantiated
- extends Person, Customer: '{' expected

[Java Language Specification, chapter 8](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html)

## #860 Part 3: Oracle DML

The live schema uses EMPLOYEES_API_CUSTOMERS and EMPLOYEES_API_FEEDBACK.
INSERT adds rows, SELECT reads them, UPDATE changes matching rows, and DELETE
removes matching rows. These are DML operations in Oracle. DDL changes the table
structure. For example, ALTER TABLE adds a column. This exercise used the
existing tables and ran no DDL. COMMIT saved the changes as a transaction.

The script inserted two customers and three linked feedback entries. The four
reads included an inner join and counts grouped by type. Each UPDATE and DELETE
affected one row and used its practice ID in the WHERE clause.

Oracle SQL*Plus completed the script and reported Commit complete. The three
search endpoints then returned the expected committed records. A direct GET for
the deleted feedback returned 404. The image below renders the HTTP status and
JSON captured from the live API.

[Oracle API response](screenshots/oracle-api-suggestion.png) ·
[Oracle SQL statements](https://docs.oracle.com/en/database/oracle/oracle-database/23/sqlrf/Types-of-SQL-Statements.html)

DbVisualizer connected to Oracle Free at localhost:1521/FREEPDB1. A read-only
join in SQL Commander verified the committed SUGGESTION and showed the updated
customer name and comment. The verification used the existing committed rows.

[DbVisualizer SQL Commander result](screenshots/dbvisualizer-oracle-sql-commander.png)
