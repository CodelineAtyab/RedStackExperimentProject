# OOP Customer & Employee — Study & PR Notes

## 1. Project Setup & Structure
- Configured `oop_employee` as a plain Java 17 Maven project (`org.example:oop_employee`) with no Spring Boot dependencies or `application.properties`.
- **Classes & Interfaces (`org.example.oop`)**:
  - **Abstract Class**: `Person` (shared `id`, `name`, `introduce()`, getters, and abstract `getRole()`).
  - **Subclasses**: `Customer` (`extends Person`), `Employee` (`extends Person`), and `Manager` (`extends Employee`).
  - **Interfaces**: `Payable` and `Notifiable`.
  - **Runner**: `Main` demonstrates polymorphic lists (`List<Person>`, `List<Payable>`, `List<Notifiable>`) and casting.

## 2. Abstract Classes vs. Interfaces
- **Abstract Class (`Person`)**: Used as a base template for closely related types (`Customer`, `Employee`). It holds shared fields (`id`, `name`), provides concrete methods (`introduce()`, `getId()`, `getName()`), and requires subclasses to implement `getRole()`.
- **Interfaces (`Payable`, `Notifiable`)**: Define behavioral contracts ("can-do" capabilities) across classes without holding instance state.

## 3. Compiler Error Experiments

### Experiment A: Instantiating an Abstract Class
```java
Person p = new Person("p-1", "Test");