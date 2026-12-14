## Part 2 – Abstract Classes and Interfaces

### Implementation

I created a separate Java Maven project using Java 17.

I created an abstract Person class and three concrete classes: Customer, Employee and Manager.

I also created four interfaces: Payable, Notifiable, Reportable and ManagerDuties.

### What I Learned

- An abstract class can contain fields, constructors, abstract methods and concrete methods.
- An interface defines abilities that a class must implement.
- `extends` is used for inheritance.
- `implements` is used when a class implements an interface.
- An interface can extend another interface.
- Java allows a class to extend only one class to avoid conflicts between inherited implementations.
- A class can implement multiple interfaces.
- Polymorphism allows different objects to be accessed through a common parent class or interface.

### Intentional Errors

| Experiment | Result |
|---|---|
| Creating an object using `new Person()` | An abstract class cannot be instantiated. |
| Employee extending Person and Customer | Class cannot extend multiple classes. |

I removed the intentional errors after testing.

### Testing

I successfully ran the Main class and verified the introductions, roles, monthly salaries, notifications, reports and leave approval.