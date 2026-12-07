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
