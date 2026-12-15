# oop-customer-employee

Plain Java 17 Maven project (no Spring) that shows abstract classes, interfaces and polymorphism.

```
mvn clean test-compile
java -cp target/classes org.almuatsam.oop.Main
```

## Class diagram

```
Person (abstract)          Payable   Notifiable   Reportable
  |                           ^          ^            ^   ^
  +-- Customer ---------------|----------+            |   |
  +-- Employee ---------------+----------+------------+   |
        |                                             ManagerDuties (extends Reportable)
        +-- Manager ---------------------------------------+
```

- `Customer extends Person implements Notifiable`
- `Employee extends Person implements Payable, Notifiable, Reportable` (one parent class, three interfaces)
- `Manager extends Employee implements ManagerDuties`

## Sample output

```
Hi, I am Salma | role: Customer
Hi, I am Khalid | role: Employee
Hi, I am Aisha | role: Manager
Khalid monthly pay: 650.0
Aisha monthly pay: 1200.0
[to Salma] Shop closes early today
[to Khalid] Shop closes early today
[to Aisha] Shop closes early today
Leave approved for Khalid by Aisha
Report for Khalid | role: Employee | monthly pay: 650.0
Report for Aisha | role: Manager | monthly pay: 1200.0
```

## Concepts

### 1. Abstract class vs interface

An abstract class is a partial class. It can hold fields, constructors and finished methods, plus abstract methods that
subclasses must fill in (`Person` has `id`, `name`, `introduce()` and the abstract `getRole()`). An interface is a pure
contract: it says what a type can do (`calculateMonthlyPay()`) and not how. Use an abstract class for "is a" with shared
state, and an interface for "can do" abilities that unrelated classes share.

### 2. extends vs implements

`extends` builds an inheritance chain between classes (`Employee extends Person`) and reuses the parent's code.
`implements` promises to provide the methods of an interface (`Employee implements Payable`). An interface extends
another interface with `extends`, never `implements`.

### 3. An interface extending another interface

`ManagerDuties extends Reportable`, so anything that implements `ManagerDuties` must offer `approveLeave(String)` and
also `writeReport()`. `Manager` gets `writeReport()` from `Employee`, which already implements it.

### 4. Why many interfaces but only one parent class

If two parent classes both had a method `pay()` with different bodies, the child would not know which one to inherit
(the "diamond problem") and there would be two copies of the parent state. Interfaces carry no state and no required
method body, so a class can combine as many as it wants: it writes the one implementation itself.

### 5. Why `new Person(...)` fails

`Person` is abstract, so part of it (`getRole()`) has no body. An object of an incomplete type could be asked to run a
method that does not exist, so the compiler refuses it. Only concrete subclasses can be created, and they can still be
stored in a `Person` variable.

```java
// Does NOT compile - kept as a comment on purpose so the project builds:
// Person p = new Person("x-1", "Nobody");
// error: Person is abstract; cannot be instantiated
```

### 6. Why extending multiple classes fails

```java
// Does NOT compile - kept as a comment on purpose so the project builds:
// class Employee extends Person, Customer { }
// error: '{' expected   (a class can extend exactly one class)
```

Java allows a single parent class to avoid the diamond problem (two inherited versions of the same field or method).
If a class needs several abilities, it implements several interfaces, as `Employee` does.
