#Part 2 - Abstract Classes and Interfaces

- Abstract class: Can have fields, constructors and methods.
- Interface: Defines what a class must do.

- extends: Inherits from another class.
- implements: Implements interface methods.

- Interface Inheritance:
An interface can extend another interface.
Example: ManagerDuties extends Reportable.

- One Parent Class : Java allows only one parent class to avoid conflicts between inherited methods. 


#Compiler Errors

- Error 1: Abstract Class

Code: new Person("4", "Sara");

Error: java: com.service.Person is abstract; cannot be instantiated

Reason: We cannot create an object directly from an abstract class.

- Error 2: Multiple Inheritance

Code: class Employee extends Person, Customer

Error: java: '{' expected

Reason: Java does not allow a class to extend two classes.

Both errors were removed after testing.