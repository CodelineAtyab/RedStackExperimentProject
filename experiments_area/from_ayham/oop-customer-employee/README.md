# Shop OOP Example


```text
mvn clean test-compile
```

## Object-oriented design

`Person` is an abstract class because every person has shared state (`id` and
`name`) and shared behavior (`introduce()`), but a generic person should not be
created directly. Its abstract `getRole()` method requires each concrete type
to provide its own role.

An interface describes an ability without holding the common person state.
`Employee` extends `Person` to inherit that shared implementation and
implements `Payable`, `Notifiable`, and `Reportable` to provide those abilities.
`extends` expresses inheritance from a class; `implements` means a class agrees
to provide the methods declared by an interface.

An interface can extend another interface to build on its contract.
`ManagerDuties` extends `Reportable`, so a manager must provide report-writing
behavior as well as `approveLeave()`.

Java allows a class to extend only one class so that it has one unambiguous
class inheritance chain for shared implementation and state. A class can
implement multiple interfaces because those define contracts rather than
multiple inherited class implementations.

## Invalid examples from the exercise

- `new Person(...)` fails at compile time because `Person` is abstract and
  cannot be instantiated directly.
- `class Employee extends Person, Customer` fails at compile time because a
  Java class may extend only one class. Here, `Customer` is also a class.

