# oop-customer-employee

## Abstract class vs interface

`Person` is an abstract class because every person has shared state and behavior: an `id`, a `name`, and an `introduce()` method. It also declares `getRole()` as abstract so each concrete kind of person supplies its own role.

An interface describes an ability a class can provide. `Payable`, `Notifiable`, and `Reportable` define behaviors without holding each object's normal state or providing a constructor. A class can implement several interfaces.

For example, `Employee` is a `Person` and can be paid, notified, and asked to write a report. `Customer` is a `Person` and can receive notifications.

## `extends` vs `implements`

A class uses `extends` to inherit from a parent class. In this project, `Customer` and `Employee` extend `Person`; `Manager` extends `Employee`.

A class uses `implements` to promise that it provides the methods declared by an interface. `Employee` implements `Payable`, `Notifiable`, and `Reportable`. `Customer` implements `Notifiable`.

## Interface inheritance

`ManagerDuties` extends `Reportable`. This means `ManagerDuties` includes the report-writing contract from `Reportable` and adds the leave-approval behavior.

`Manager` implements `ManagerDuties`. It inherits the report-writing implementation from `Employee` and provides the manager-specific leave-approval behavior.

## Why Java allows one parent class

A Java class can extend only one class. If a class could inherit implementations from two parent classes that defined the same method differently, Java would need to decide which implementation to use. Limiting a class to one parent avoids that class-inheritance ambiguity.

A class can implement multiple interfaces because interfaces primarily define method contracts. A class can provide implementations for all those abilities. If interfaces provide conflicting `default` methods, the implementing class must resolve the conflict.

## Compiler experiments

### Trying to instantiate `Person`

`Person` is abstract, so it cannot be instantiated directly. The compiler reports that `Person` is abstract and cannot be instantiated. A concrete subclass such as `Customer`, `Employee`, or `Manager` can be instantiated after it implements `getRole()`.

### Trying to extend two classes

Java does not allow a class declaration to extend both `Person` and `Customer`. The compiler reports a syntax error because a class can have only one superclass. `Customer` itself already extends `Person`.