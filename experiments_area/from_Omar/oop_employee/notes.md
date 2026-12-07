# OOP Customer & Employee — Study & PR Notes

## 1. Abstract Classes vs. Interfaces
- **Abstract Class (`Person`)**: Used as a base template for closely related types (`Customer`, `Employee`). It holds shared state (`id`, `name`), provides concrete helper methods (`introduce()`, `getId()`, `getName()`), and enforces subclass-specific behavior via an abstract method (`getRole()`).
- **Interfaces (`Payable`, `Notifiable`, `Reportable`, `ManagerDuties`)**: Define behavioral contracts ("can-do" capabilities) across unrelated or partially related types without carrying instance state.
- **Interface Inheritance (`ManagerDuties extends Reportable`)**: One interface extends another using `extends`, combining `writeReport()` and `approveLeave(String employeeName)` into a single contract for `Manager`.

## 2. Compiler Error Experiments

### Experiment A: Instantiating an Abstract Class
```java
Person p = new Person("p-1", "Test");