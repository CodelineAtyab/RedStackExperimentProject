# Part 2 
## Abstract Class vs Interface
- Abstract class: A parent class that cannot be used to create an object directly
- Interface: Defines what a class can do

## Error 1 --> Creating an object from Person( Person person = new Person("P001", "Ali");)
## the error (java: com.example.oop.Person is abstract; cannot be instantiated)
 person--> abstract class so we can not create object directly from it  



## Error 2 -->public class Employee extends Person, Customer implements Payable, Notifiable, Reportable {
## the error (:3:37java: '{' expected))
because Java does not allow a class to extend more than one class