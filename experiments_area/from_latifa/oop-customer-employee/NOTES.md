# Task #860 – Part 2: Abstract Classes and Interfaces

## What I learned

- An abstract class can have fields, constructors, abstract methods and completed methods.
- An interface defines what a class can do.
- `extends` is used to inherit a class or another interface.
- `implements` is used when a class implements an interface.
- Java allows a class to extend only one class to avoid ambiguity, but it can implement multiple interfaces.

## Implementation
I created an abstract Person class and four interfaces: Payable, Notifiable, Reportable and ManagerDuties.
Customer and Employee extend Person, while Manager extends Employee. ManagerDuties extends Reportable.
I used `List<Person>`, `List<Payable>` and `List<Notifiable>` to practise polymorphism.

## Error Testing
1. I tried to create an object from Person. I received the error `Person is abstract; cannot be instantiated` because an abstract class cannot be instantiated directly.
2. I tried to make Employee extend both Person and Customer. I received the error `'{‘ expected` because Java does not allow a class to extend multiple classes.

I removed both errors and compiled the project successfully.
The testing screenshots are saved in the screenshots folder.


## Part 3 – SQL DML in DbVisualizer

I connected DbVisualizer to Oracle and practised CRUD operations using SQL.

- INSERT: Added two customers and three feedback records.
- SELECT: Retrieved data using WHERE, JOIN, COUNT and GROUP BY.
- UPDATE: Changed a feedback comment and a customer name.
- DELETE: Deleted one feedback record.
- COMMIT: Saved the database changes.

### What I learned

DDL changes the database structure, for example, `CREATE TABLE`.

DML works with the data inside tables, for example, `INSERT INTO`.

JOIN combines data from related tables, while GROUP BY groups records based on a column.

I used WHERE in every UPDATE and DELETE statement to avoid changing other records.

### Testing

I tested `GET /feedbacks/type/SUGGESTION` in Swagger UI and received 200 OK. The records inserted using SQL appeared successfully in the API.

All SQL statements are saved in `dml-practice.sql`, and the testing screenshots are saved in the screenshots folder.